package velrondevs.botania.common.crafting;

import velrondevs.botania.api.recipe.BotaniaRecipe;
import com.google.common.base.Preconditions;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.NotNull;

import velrondevs.botania.common.crafting.recipe.RecipeUtils;
import velrondevs.botania.common.item.material.RuneItem;
import velrondevs.botania.registry.BotaniaBlocks;
import velrondevs.botania.registry.BotaniaRecipeTypes;

import java.util.ArrayList;
import java.util.List;

public class RunicAltarRecipe implements velrondevs.botania.api.recipe.RunicAltarRecipe {
	private static final int MAX_INPUTS = 16;

	private final ItemStackTemplate output;
	/** Ingredients that are consumed by the craft. */
	private final NonNullList<Ingredient> inputs;
	/** Ingredients that have to be present but are returned unchanged. */
	private NonNullList<Ingredient> catalysts = NonNullList.create();
	/** Consumed ingredients followed by the catalysts (everything that has to be placed in the altar). */
	private NonNullList<Ingredient> allInputs;
	private final int mana;
	private final boolean returnRunes;

	public RunicAltarRecipe(ItemStack output, int mana, Ingredient... inputs) {
		this(ItemStackTemplate.fromNonEmptyStack(output), mana, inputs);
	}

	public RunicAltarRecipe(ItemStackTemplate output, int mana, Ingredient... inputs) {
		this(output, mana, true, inputs);
	}

	public RunicAltarRecipe(ItemStackTemplate output, int mana, boolean returnRunes, Ingredient... inputs) {
		Preconditions.checkArgument(inputs.length <= MAX_INPUTS, "Cannot have more than 16 ingredients");
		this.output = output;
		this.inputs = RecipeUtils.ingredientList(inputs);
		this.allInputs = this.inputs;
		this.mana = mana;
		this.returnRunes = returnRunes;
	}

	/**
	 * Sets the catalysts of this recipe: ingredients that have to be in the altar but are given back
	 * unchanged when the craft completes. Ingredients and catalysts together cannot exceed 16 entries.
	 */
	public RunicAltarRecipe setCatalysts(List<Ingredient> catalysts) {
		Preconditions.checkArgument(inputs.size() + catalysts.size() <= MAX_INPUTS, "Cannot have more than 16 ingredients and catalysts in total");
		this.catalysts = RecipeUtils.ingredientList(catalysts);
		if (this.catalysts.isEmpty()) {
			this.allInputs = this.inputs;
		} else {
			NonNullList<Ingredient> all = NonNullList.create();
			all.addAll(this.inputs);
			all.addAll(this.catalysts);
			this.allInputs = all;
		}
		return this;
	}

	@Override
	public boolean matches(RecipeInput inv, @NotNull Level world) {
		return RecipeUtils.matches(allInputs, inv, null);
	}

	@NotNull
	@Override
	public NonNullList<ItemStack> getRemainingItems(@NotNull RecipeInput inv) {
		IntSet catalystSlots = findCatalystSlots(inv);
		NonNullList<ItemStack> remaining = NonNullList.withSize(inv.size(), ItemStack.EMPTY);
		for (int i = 0; i < inv.size(); i++) {
			ItemStack stack = inv.getItem(i);
			if (stack.isEmpty()) {
				continue;
			}
			if (catalystSlots.contains(i) || (returnRunes && stack.getItem() instanceof RuneItem)) {
				remaining.set(i, stack.copy());
			} else {
				ItemStackTemplate remainder = stack.getCraftingRemainder();
				if (remainder != null) {
					remaining.set(i, remainder.create());
				}
			}
		}
		return remaining;
	}

	private IntSet findCatalystSlots(RecipeInput inv) {
		IntSet slots = new IntOpenHashSet();
		for (Ingredient catalyst : catalysts) {
			for (int i = 0; i < inv.size(); i++) {
				if (!slots.contains(i) && catalyst.test(inv.getItem(i))) {
					slots.add(i);
					break;
				}
			}
		}
		return slots;
	}

	@NotNull
	@Override
	public final ItemStack getResultItem(@NotNull HolderLookup.Provider registries) {
		return output.create();
	}

	@NotNull
	@Override
	public ItemStack assemble(@NotNull RecipeInput inv, @NotNull HolderLookup.Provider registries) {
		return getResultItem(registries).copy();
	}

	/**
	 * @return Every ingredient that has to be placed in the altar: the consumed ingredients followed by the catalysts.
	 */
	@NotNull
	@Override
	public NonNullList<Ingredient> getIngredients() {
		return allInputs;
	}

	@Override
	public List<Ingredient> getCatalysts() {
		return catalysts;
	}

	@NotNull
	@Override
	public ItemStack getToastSymbol() {
		return new ItemStack(BotaniaBlocks.runeAltar);
	}

	@NotNull
	@Override
	public RecipeSerializer<? extends BotaniaRecipe> getSerializer() {
		return BotaniaRecipeTypes.RUNE_SERIALIZER;
	}

	@Override
	public int getManaUsage() {
		return mana;
	}

	@Override
	public boolean returnsRunes() {
		return returnRunes;
	}

	@FunctionalInterface
	public interface Factory<T extends RunicAltarRecipe> {
		T create(ItemStackTemplate output, int mana, boolean returnRunes, Ingredient... inputs);
	}

	public static class Serializer<T extends RunicAltarRecipe> implements BotaniaRecipeSerializer<T> {
		private final MapCodec<T> codec;
		private final StreamCodec<RegistryFriendlyByteBuf, T> streamCodec;

		public Serializer(Factory<T> factory) {
			this.codec = RecordCodecBuilder.mapCodec(instance -> instance.group(
					net.minecraft.world.item.ItemStackTemplate.CODEC.fieldOf("output").forGetter(recipe -> ((RunicAltarRecipe) recipe).output),
					Codec.INT.fieldOf("mana").forGetter(recipe -> ((RunicAltarRecipe) recipe).mana),
					RecipeUtils.INGREDIENTS_CODEC.fieldOf("ingredients").forGetter(recipe -> ((RunicAltarRecipe) recipe).inputs),
					RecipeUtils.INGREDIENTS_CODEC.optionalFieldOf("catalysts", List.of()).forGetter(recipe -> new ArrayList<>(((RunicAltarRecipe) recipe).catalysts)),
					Codec.BOOL.optionalFieldOf("return_runes", true).forGetter(recipe -> ((RunicAltarRecipe) recipe).returnRunes)
			).apply(instance, (output, mana, inputs, catalysts, returnRunes) -> build(factory, output, mana, inputs, catalysts, returnRunes)));
			this.streamCodec = StreamCodec.of(
					(buf, recipe) -> {
						RecipeUtils.INGREDIENTS_STREAM_CODEC.encode(buf, ((RunicAltarRecipe) recipe).inputs);
						RecipeUtils.INGREDIENTS_STREAM_CODEC.encode(buf, ((RunicAltarRecipe) recipe).catalysts);
						ItemStackTemplate.STREAM_CODEC.encode(buf, ((RunicAltarRecipe) recipe).output);
						buf.writeVarInt(recipe.getManaUsage());
						buf.writeBoolean(recipe.returnsRunes());
					},
					buf -> {
						List<Ingredient> inputs = RecipeUtils.INGREDIENTS_STREAM_CODEC.decode(buf);
						List<Ingredient> catalysts = RecipeUtils.INGREDIENTS_STREAM_CODEC.decode(buf);
						ItemStackTemplate output = ItemStackTemplate.STREAM_CODEC.decode(buf);
						int mana = buf.readVarInt();
						boolean returnRunes = buf.readBoolean();
						return build(factory, output, mana, inputs, catalysts, returnRunes);
					});
		}

		private static <R extends RunicAltarRecipe> R build(Factory<R> factory, ItemStackTemplate output, int mana, List<Ingredient> inputs, List<Ingredient> catalysts, boolean returnRunes) {
			R recipe = factory.create(output, mana, returnRunes, inputs.toArray(new Ingredient[0]));
			recipe.setCatalysts(catalysts);
			return recipe;
		}

		@Override
		public MapCodec<T> codec() {
			return codec;
		}

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, T> streamCodec() {
			return streamCodec;
		}
	}

}

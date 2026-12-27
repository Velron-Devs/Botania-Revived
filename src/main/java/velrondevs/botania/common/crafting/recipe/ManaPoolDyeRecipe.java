package velrondevs.botania.common.crafting.recipe;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import org.jetbrains.annotations.NotNull;

import velrondevs.botania.common.block.mana.ManaPoolBlock;

import java.util.Optional;

/**
 * Dyes a mana pool item with a dye (shapeless: one mana pool, one dye). The dye is stored on the item as a block state
 * component, which is applied when the pool is placed. A pool that already has a different color is re-dyed.
 */
public class ManaPoolDyeRecipe extends CustomRecipe {
	public static final RecipeSerializer<ManaPoolDyeRecipe> SERIALIZER = new SimpleCraftingRecipeSerializer<>(ManaPoolDyeRecipe::new);

	public ManaPoolDyeRecipe(CraftingBookCategory category) {
		super(category);
	}

	@Override
	public boolean matches(@NotNull CraftingInput input, @NotNull Level level) {
		ItemStack pool = ItemStack.EMPTY;
		DyeColor dye = null;

		for (int i = 0; i < input.size(); i++) {
			ItemStack stack = input.getItem(i);
			if (stack.isEmpty()) {
				continue;
			}
			if (Block.byItem(stack.getItem()) instanceof ManaPoolBlock && pool.isEmpty()) {
				pool = stack;
			} else if (stack.getItem() instanceof DyeItem dyeItem && dye == null) {
				dye = dyeItem.getDyeColor();
			} else {
				return false;
			}
		}

		return !pool.isEmpty() && dye != null && !ManaPoolBlock.getItemColor(pool).equals(Optional.of(dye));
	}

	@NotNull
	@Override
	public ItemStack assemble(@NotNull CraftingInput input, @NotNull HolderLookup.Provider registries) {
		ItemStack pool = ItemStack.EMPTY;
		DyeColor dye = null;

		for (int i = 0; i < input.size(); i++) {
			ItemStack stack = input.getItem(i);
			if (stack.isEmpty()) {
				continue;
			}
			if (Block.byItem(stack.getItem()) instanceof ManaPoolBlock && pool.isEmpty()) {
				pool = stack;
			} else if (stack.getItem() instanceof DyeItem dyeItem && dye == null) {
				dye = dyeItem.getDyeColor();
			}
		}

		if (pool.isEmpty() || dye == null) {
			return ItemStack.EMPTY;
		}
		ItemStack result = pool.copyWithCount(1);
		ManaPoolBlock.setItemColor(result, Optional.of(dye));
		return result;
	}

	@Override
	public boolean canCraftInDimensions(int width, int height) {
		return width * height >= 2;
	}

	@NotNull
	@Override
	public RecipeSerializer<?> getSerializer() {
		return SERIALIZER;
	}
}

package velrondevs.botania.common.crafting.recipe;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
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
	public static final RecipeSerializer<ManaPoolDyeRecipe> SERIALIZER = RecipeUtils.simpleSerializer(ManaPoolDyeRecipe::new);

	public ManaPoolDyeRecipe() {}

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
			} else if (dye == null && stack.get(DataComponents.DYE) instanceof DyeColor stackDye) {
				dye = stackDye;
			} else {
				return false;
			}
		}

		return !pool.isEmpty() && dye != null && !ManaPoolBlock.getItemColor(pool).equals(Optional.of(dye));
	}

	@NotNull
	@Override
	public ItemStack assemble(@NotNull CraftingInput input) {
		ItemStack pool = ItemStack.EMPTY;
		DyeColor dye = null;

		for (int i = 0; i < input.size(); i++) {
			ItemStack stack = input.getItem(i);
			if (stack.isEmpty()) {
				continue;
			}
			if (Block.byItem(stack.getItem()) instanceof ManaPoolBlock && pool.isEmpty()) {
				pool = stack;
			} else if (dye == null && stack.get(DataComponents.DYE) instanceof DyeColor stackDye) {
				dye = stackDye;
			}
		}

		if (pool.isEmpty() || dye == null) {
			return ItemStack.EMPTY;
		}
		ItemStack result = pool.copyWithCount(1);
		ManaPoolBlock.setItemColor(result, Optional.of(dye));
		return result;
	}

	@NotNull
	@Override
	public RecipeSerializer<? extends CustomRecipe> getSerializer() {
		return SERIALIZER;
	}
}

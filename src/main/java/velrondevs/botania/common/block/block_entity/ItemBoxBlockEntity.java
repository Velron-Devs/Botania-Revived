package velrondevs.botania.common.block.block_entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueOutput;

import org.jetbrains.annotations.NotNull;

import velrondevs.botania.common.block.ItemBoxKind;

/**
 * Keeps its contents in the item when broken, like a shulker box
 */
public abstract class ItemBoxBlockEntity extends ExposedSimpleInventoryBlockEntity {
	protected ItemBoxBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	protected SimpleContainer createItemHandler(ItemBoxKind kind) {
		return new Inventory(kind.getSize()) {
			@Override
			public boolean canPlaceItem(int slot, @NotNull ItemStack stack) {
				return stack.is(kind.getItemForSlot(slot));
			}
		};
	}

	// The loot table keeps the contents inside the item, so nothing is scattered
	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {}

	@Override
	protected void collectImplicitComponents(DataComponentMap.@NotNull Builder components) {
		super.collectImplicitComponents(components);
		if (!getItemHandler().isEmpty()) {
			NonNullList<ItemStack> items = NonNullList.withSize(inventorySize(), ItemStack.EMPTY);
			for (int i = 0; i < inventorySize(); i++) {
				items.set(i, getItemHandler().getItem(i).copy());
			}
			components.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items));
		}
	}

	@Override
	protected void applyImplicitComponents(@NotNull DataComponentGetter input) {
		super.applyImplicitComponents(input);
		NonNullList<ItemStack> items = NonNullList.withSize(inventorySize(), ItemStack.EMPTY);
		input.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(items);
		for (int i = 0; i < inventorySize(); i++) {
			getItemHandler().setItem(i, items.get(i));
		}
	}

	@SuppressWarnings("deprecation")
	@Override
	public void removeComponentsFromTag(@NotNull ValueOutput output) {
		super.removeComponentsFromTag(output);
		output.discard("Items");
	}
}

package velrondevs.botania.common.block;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import org.jetbrains.annotations.NotNull;

import velrondevs.botania.client.gui.bag.RuneBoxContainer;
import velrondevs.botania.common.block.block_entity.RuneBoxBlockEntity;
import velrondevs.botania.common.item.FlowerPouchItem;
import velrondevs.botania.common.item.PetalPouchItem;
import velrondevs.botania.registry.BotaniaBlocks;
import velrondevs.botania.registry.BotaniaItems;

import java.util.function.IntFunction;

/**
 * The boxes with one fixed item per slot
 */
public enum ItemBoxKind {
	RUNE(RuneBoxBlockEntity.SIZE, 35, RuneBoxBlockEntity::getItemForSlot),
	FLOWER(FlowerPouchItem.SIZE, 26, FlowerPouchItem::getFlowerForSlot),
	PETAL(PetalPouchItem.SIZE, 26, PetalPouchItem::getItemForSlot);

	private static final int COLUMNS = 8;

	private final int size;
	private final int top;
	private final IntFunction<Item> filter;

	ItemBoxKind(int size, int top, IntFunction<Item> filter) {
		this.size = size;
		this.top = top;
		this.filter = filter;
	}

	public int getSize() {
		return size;
	}

	public Item getItemForSlot(int slot) {
		return filter.apply(slot);
	}

	public int getSlotFor(ItemStack stack) {
		for (int i = 0; i < size; i++) {
			if (stack.is(getItemForSlot(i))) {
				return i;
			}
		}
		return -1;
	}

	// An incomplete last row is centered
	public int getSlotX(int slot) {
		int rowLength = Math.min(COLUMNS, size - slot / COLUMNS * COLUMNS);
		return 17 + (slot % COLUMNS) * 18 + (COLUMNS - rowLength) * 9;
	}

	public int getSlotY(int slot) {
		return top + slot / COLUMNS * 18;
	}

	public SimpleContainer createContainer() {
		return new SimpleContainer(size) {
			@Override
			public boolean canPlaceItem(int slot, @NotNull ItemStack stack) {
				return stack.is(getItemForSlot(slot));
			}
		};
	}

	public Block getBlock() {
		return switch (this) {
			case RUNE -> BotaniaBlocks.runeBox;
			case FLOWER -> BotaniaBlocks.flowerBox;
			case PETAL -> BotaniaBlocks.petalBox;
		};
	}

	public MenuType<RuneBoxContainer> getMenuType() {
		return switch (this) {
			case RUNE -> BotaniaItems.RUNE_BOX_CONTAINER;
			case FLOWER -> BotaniaItems.FLOWER_BOX_CONTAINER;
			case PETAL -> BotaniaItems.PETAL_BOX_CONTAINER;
		};
	}
}

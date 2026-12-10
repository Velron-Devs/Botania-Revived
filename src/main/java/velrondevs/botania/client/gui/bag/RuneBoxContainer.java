package velrondevs.botania.client.gui.bag;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.NotNull;

import velrondevs.botania.client.gui.SlotLocked;
import velrondevs.botania.common.block.ItemBoxKind;

/**
 * Menu of the boxes with one fixed item per slot (runes, flowers and petals), also the base of the rune pouch
 */
public class RuneBoxContainer extends AbstractContainerMenu {
	public static RuneBoxContainer fromNetwork(int windowId, Inventory inv, FriendlyByteBuf buf) {
		return createClientMenu(ItemBoxKind.RUNE, windowId, inv);
	}

	public static RuneBoxContainer flowerBoxFromNetwork(int windowId, Inventory inv, FriendlyByteBuf buf) {
		return createClientMenu(ItemBoxKind.FLOWER, windowId, inv);
	}

	public static RuneBoxContainer petalBoxFromNetwork(int windowId, Inventory inv, FriendlyByteBuf buf) {
		return createClientMenu(ItemBoxKind.PETAL, windowId, inv);
	}

	private static RuneBoxContainer createClientMenu(ItemBoxKind kind, int windowId, Inventory inv) {
		return new RuneBoxContainer(kind, windowId, inv, kind.createContainer(), ContainerLevelAccess.NULL);
	}

	public final ItemBoxKind kind;
	public final Container boxInv;
	private final ContainerLevelAccess access;

	public RuneBoxContainer(ItemBoxKind kind, int windowId, Inventory playerInv, Container boxInv, ContainerLevelAccess access) {
		this(kind.getMenuType(), kind, windowId, playerInv, boxInv, access, ItemStack.EMPTY);
	}

	// For rune holding items; the slot of the opened item is locked
	protected RuneBoxContainer(MenuType<?> type, int windowId, Inventory playerInv, Container boxInv, ContainerLevelAccess access, ItemStack lockedStack) {
		this(type, ItemBoxKind.RUNE, windowId, playerInv, boxInv, access, lockedStack);
	}

	private RuneBoxContainer(MenuType<?> type, ItemBoxKind kind, int windowId, Inventory playerInv, Container boxInv, ContainerLevelAccess access, ItemStack lockedStack) {
		super(type, windowId);
		this.kind = kind;
		this.boxInv = boxInv;
		this.access = access;

		for (int i = 0; i < kind.getSize(); ++i) {
			int slot = i;
			addSlot(new Slot(boxInv, slot, kind.getSlotX(slot), kind.getSlotY(slot)) {
				@Override
				public boolean mayPlace(@NotNull ItemStack stack) {
					return stack.is(kind.getItemForSlot(slot));
				}
			});
		}

		for (int row = 0; row < 3; ++row) {
			for (int col = 0; col < 9; ++col) {
				addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 120 + row * 18));
			}
		}

		for (int i = 0; i < 9; ++i) {
			if (!lockedStack.isEmpty() && playerInv.getItem(i) == lockedStack) {
				addSlot(new SlotLocked(playerInv, i, 8 + i * 18, 178));
			} else {
				addSlot(new Slot(playerInv, i, 8 + i * 18, 178));
			}
		}
	}

	@Override
	public boolean stillValid(@NotNull Player player) {
		return stillValid(access, player, kind.getBlock());
	}

	@NotNull
	@Override
	public ItemStack quickMoveStack(@NotNull Player player, int slotIndex) {
		ItemStack result = ItemStack.EMPTY;
		Slot slot = slots.get(slotIndex);

		if (slot.hasItem()) {
			ItemStack stack = slot.getItem();
			result = stack.copy();

			if (slotIndex < kind.getSize()) {
				if (!moveItemStackTo(stack, kind.getSize(), slots.size(), true)) {
					return ItemStack.EMPTY;
				}
			} else {
				int target = kind.getSlotFor(stack);
				if (target < 0 || !moveItemStackTo(stack, target, target + 1, false)) {
					return ItemStack.EMPTY;
				}
			}

			if (stack.isEmpty()) {
				slot.set(ItemStack.EMPTY);
			} else {
				slot.setChanged();
			}

			if (stack.getCount() == result.getCount()) {
				return ItemStack.EMPTY;
			}

			slot.onTake(player, stack);
		}

		return result;
	}
}

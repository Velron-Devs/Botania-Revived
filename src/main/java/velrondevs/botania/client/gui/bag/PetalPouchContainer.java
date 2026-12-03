package velrondevs.botania.client.gui.bag;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.NotNull;

import velrondevs.botania.client.gui.SlotLocked;
import velrondevs.botania.common.item.PetalPouchItem;
import velrondevs.botania.registry.BotaniaItems;

public class PetalPouchContainer extends AbstractContainerMenu {
	public static PetalPouchContainer fromNetwork(int windowId, Inventory inv, FriendlyByteBuf buf) {
		InteractionHand hand = buf.readBoolean() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
		return new PetalPouchContainer(windowId, inv, inv.player.getItemInHand(hand));
	}

	private final ItemStack pouch;
	public final Container petalPouchInv;

	public PetalPouchContainer(int windowId, Inventory playerInv, ItemStack pouch) {
		super(BotaniaItems.PETAL_POUCH_CONTAINER, windowId);

		this.pouch = pouch;
		if (!playerInv.player.level().isClientSide) {
			petalPouchInv = PetalPouchItem.getInventory(pouch);
		} else {
			petalPouchInv = new SimpleContainer(PetalPouchItem.SIZE);
		}

		for (int row = 0; row < 4; ++row) {
			for (int col = 0; col < 8; ++col) {
				int slot = col + row * 8;
				addSlot(new Slot(petalPouchInv, slot, 17 + col * 18, 26 + row * 18) {
					@Override
					public boolean mayPlace(@NotNull ItemStack stack) {
						return stack.is(PetalPouchItem.getItemForSlot(slot));
					}
				});
			}
		}

		for (int row = 0; row < 3; ++row) {
			for (int col = 0; col < 9; ++col) {
				addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 120 + row * 18));
			}
		}

		for (int i = 0; i < 9; ++i) {
			if (playerInv.getItem(i) == pouch) {
				addSlot(new SlotLocked(playerInv, i, 8 + i * 18, 178));
			} else {
				addSlot(new Slot(playerInv, i, 8 + i * 18, 178));
			}
		}

	}

	@Override
	public boolean stillValid(@NotNull Player player) {
		ItemStack main = player.getMainHandItem();
		ItemStack off = player.getOffhandItem();
		return !main.isEmpty() && main == pouch || !off.isEmpty() && off == pouch;
	}

	@NotNull
	@Override
	public ItemStack quickMoveStack(Player player, int slotIndex) {
		ItemStack itemstack = ItemStack.EMPTY;
		Slot slot = slots.get(slotIndex);

		if (slot.hasItem()) {
			ItemStack itemstack1 = slot.getItem();
			itemstack = itemstack1.copy();

			if (slotIndex < 32) {
				if (!moveItemStackTo(itemstack1, 32, 68, true)) {
					return ItemStack.EMPTY;
				}
			} else {
				int slotId = PetalPouchItem.getSlotFor(itemstack);
				if (slotId >= 0 && slotId < 32) {
					Slot destination = slots.get(slotId);
					if (destination.mayPlace(itemstack) && !moveItemStackTo(itemstack1, slotId, slotId + 1, true)) {
						return ItemStack.EMPTY;
					}
				}
			}

			if (itemstack1.isEmpty()) {
				slot.set(ItemStack.EMPTY);
			} else {
				slot.setChanged();
			}

			if (itemstack1.getCount() == itemstack.getCount()) {
				return ItemStack.EMPTY;
			}

			slot.onTake(player, itemstack1);
		}

		return itemstack;
	}

}

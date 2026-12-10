package velrondevs.botania.client.gui.bag;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.NotNull;

import velrondevs.botania.common.block.block_entity.RuneBoxBlockEntity;
import velrondevs.botania.common.item.RunePouchItem;
import velrondevs.botania.registry.BotaniaItems;

public class RunePouchContainer extends RuneBoxContainer {
	public static RunePouchContainer fromNetwork(int windowId, Inventory inv, FriendlyByteBuf buf) {
		InteractionHand hand = buf.readBoolean() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
		return new RunePouchContainer(windowId, inv, inv.player.getItemInHand(hand));
	}

	private final ItemStack pouch;

	public RunePouchContainer(int windowId, Inventory playerInv, ItemStack pouch) {
		super(BotaniaItems.RUNE_POUCH_CONTAINER, windowId, playerInv, createInventory(playerInv, pouch),
				ContainerLevelAccess.NULL, pouch);
		this.pouch = pouch;
	}

	private static Container createInventory(Inventory playerInv, ItemStack pouch) {
		return playerInv.player.level().isClientSide() ? RuneBoxBlockEntity.createContainer() : RunePouchItem.getInventory(pouch);
	}

	@Override
	public boolean stillValid(@NotNull Player player) {
		ItemStack main = player.getMainHandItem();
		ItemStack off = player.getOffhandItem();
		return !main.isEmpty() && main == pouch || !off.isEmpty() && off == pouch;
	}
}

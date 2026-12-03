package velrondevs.botania.common.handler;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import velrondevs.botania.api.mana.ManaItemHandler;
import velrondevs.botania.common.lib.BotaniaTags;

public final class ManaRepairHandler {
	public static final int MANA_PER_DURABILITY = 120;

	private ManaRepairHandler() {}

	public static void onPlayerTick(PlayerTickEvent.Post event) {
		Player player = event.getEntity();
		if (player.level().isClientSide()) {
			return;
		}
		Inventory inventory = player.getInventory();
		for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
			ItemStack stack = inventory.getItem(slot);
			if (stack.isDamaged() && stack.is(BotaniaTags.Items.MANA_REPAIRABLE)
					&& ManaItemHandler.instance().requestManaExactForTool(stack, player, MANA_PER_DURABILITY, true)) {
				stack.setDamageValue(stack.getDamageValue() - 1);
			}
		}
	}
}

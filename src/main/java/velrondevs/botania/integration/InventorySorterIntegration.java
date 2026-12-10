package velrondevs.botania.integration;

import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.InterModComms;
import net.neoforged.fml.event.lifecycle.InterModEnqueueEvent;

import velrondevs.botania.registry.BotaniaItems;

public final class InventorySorterIntegration {
	public static final String MOD_ID = "inventorysorter";

	private InventorySorterIntegration() {}

	public static void init(IEventBus modBus) {
		modBus.addListener(InventorySorterIntegration::sendImc);
	}

	private static void sendImc(InterModEnqueueEvent evt) {
		InterModComms.sendTo(MOD_ID, "containerblacklist",
				() -> BuiltInRegistries.MENU.getKey(BotaniaItems.FLOWER_BAG_CONTAINER));
		InterModComms.sendTo(MOD_ID, "containerblacklist",
				() -> BuiltInRegistries.MENU.getKey(BotaniaItems.PETAL_POUCH_CONTAINER));
		InterModComms.sendTo(MOD_ID, "containerblacklist",
				() -> BuiltInRegistries.MENU.getKey(BotaniaItems.RUNE_BOX_CONTAINER));
		InterModComms.sendTo(MOD_ID, "containerblacklist",
				() -> BuiltInRegistries.MENU.getKey(BotaniaItems.FLOWER_BOX_CONTAINER));
		InterModComms.sendTo(MOD_ID, "containerblacklist",
				() -> BuiltInRegistries.MENU.getKey(BotaniaItems.PETAL_BOX_CONTAINER));
		InterModComms.sendTo(MOD_ID, "containerblacklist",
				() -> BuiltInRegistries.MENU.getKey(BotaniaItems.RUNE_POUCH_CONTAINER));
	}
}

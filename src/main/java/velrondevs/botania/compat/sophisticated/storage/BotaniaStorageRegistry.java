package velrondevs.botania.compat.sophisticated.storage;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.p3pp3rf1y.sophisticatedstorage.Config;
import net.p3pp3rf1y.sophisticatedstorage.block.BarrelBlock;
import net.p3pp3rf1y.sophisticatedstorage.block.ChestBlock;
import net.p3pp3rf1y.sophisticatedstorage.block.TankBlock;
import net.p3pp3rf1y.sophisticatedstorage.block.TankItemStorageWrapper;
import net.p3pp3rf1y.sophisticatedstorage.init.ModBlocks;
import net.p3pp3rf1y.sophisticatedstorage.item.TankBlockItem;

import velrondevs.botania.common.lib.LibMisc;
import velrondevs.botania.compat.sophisticated.SophisticatedConfig;
import velrondevs.botania.module.ModuleContext;

import java.util.Collection;
import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.Map;

public final class BotaniaStorageRegistry {
	private static final Map<BotaniaStorageTier, BarrelBlock> BARRELS = new EnumMap<>(BotaniaStorageTier.class);
	private static final Map<BotaniaStorageTier, ChestBlock> CHESTS = new EnumMap<>(BotaniaStorageTier.class);
	private static final Map<BotaniaStorageTier, TankBlock> TANKS = new EnumMap<>(BotaniaStorageTier.class);
	private static final Map<BotaniaStorageTier, TankBlockItem> TANK_ITEMS = new EnumMap<>(BotaniaStorageTier.class);
	private static final Map<BotaniaStorageTier, BlockItem> BARREL_ITEMS = new EnumMap<>(BotaniaStorageTier.class);
	private static final Map<BotaniaStorageTier, BlockItem> CHEST_ITEMS = new EnumMap<>(BotaniaStorageTier.class);
	private static final Map<BotaniaStorageTier, Item> UPGRADES = new EnumMap<>(BotaniaStorageTier.class);
	private static final Map<Block, BotaniaStorageTier> TIERS = new IdentityHashMap<>();

	private BotaniaStorageRegistry() {}

	public static void register(ModuleContext ctx) {
		ctx.bindBlocks(consumer -> {
			create();
			for (BotaniaStorageTier tier : BotaniaStorageTier.active()) {
				consumer.accept(BARRELS.get(tier), id(tier.barrelName()));
				consumer.accept(CHESTS.get(tier), id(tier.chestName()));
				consumer.accept(TANKS.get(tier), id(tier.tankName()));
			}
		});
		ctx.bind(Registries.ITEM, consumer -> {
			create();
			for (BotaniaStorageTier tier : BotaniaStorageTier.active()) {
				consumer.accept(BARREL_ITEMS.get(tier), id(tier.barrelName()));
				consumer.accept(CHEST_ITEMS.get(tier), id(tier.chestName()));
				consumer.accept(TANK_ITEMS.get(tier), id(tier.tankName()));
			}
		});
		ctx.bindItems(consumer -> {
			create();
			for (BotaniaStorageTier tier : BotaniaStorageTier.active()) {
				consumer.accept(UPGRADES.get(tier), id(tier.upgradeName()));
			}
		});
		ctx.modBus().addListener((BlockEntityTypeAddBlocksEvent event) -> {
			event.modify(ModBlocks.BARREL_BLOCK_ENTITY_TYPE.get(), BARRELS.values().toArray(Block[]::new));
			event.modify(ModBlocks.CHEST_BLOCK_ENTITY_TYPE.get(), CHESTS.values().toArray(Block[]::new));
			event.modify(ModBlocks.TANK_BLOCK_ENTITY_TYPE.get(), TANKS.values().toArray(Block[]::new));
		});
		ctx.modBus().addListener((RegisterCapabilitiesEvent event) -> {
			create();
			event.registerItem(Capabilities.Fluid.ITEM, (stack, access) -> TankItemStorageWrapper.getCapability(stack), TANK_ITEMS.values().toArray(Item[]::new));
		});
	}

	public static void addCreativeTabItems(CreativeModeTab.Output output) {
		for (BotaniaStorageTier tier : BotaniaStorageTier.active()) {
			BotaniaStorageStacks.addCreativeVariants(output, BARRELS.get(tier));
			BotaniaStorageStacks.addCreativeVariants(output, CHESTS.get(tier));
			output.accept(TANKS.get(tier));
		}
	}

	private static void create() {
		if (!BARRELS.isEmpty()) {
			return;
		}
		for (BotaniaStorageTier tier : BotaniaStorageTier.active()) {
			TierStorageConfig config = new TierStorageConfig(tier);
			BarrelBlock barrel = new BarrelBlock(config, tier.explosionResistance(), Block.Properties.of());
			ChestBlock chest = new ChestBlock(config, tier.explosionResistance(), Block.Properties.of());
			BARRELS.put(tier, barrel);
			CHESTS.put(tier, chest);
			TankBlock tank = new TankBlock(BotaniaTankConfigs.tankTier(tier), Block.Properties.of());
			TANKS.put(tier, tank);
			TANK_ITEMS.put(tier, new TankBlockItem(tank, properties(tier)));
			TIERS.put(tank, tier);
			BARREL_ITEMS.put(tier, new BotaniaBarrelBlockItem(barrel, properties(tier)));
			CHEST_ITEMS.put(tier, new BotaniaChestBlockItem(chest, properties(tier)));
			UPGRADES.put(tier, new BotaniaStorageTierUpgradeItem(tier));
			TIERS.put(barrel, tier);
			TIERS.put(chest, tier);
		}
	}

	private static Item.Properties properties(BotaniaStorageTier tier) {
		Item.Properties properties = new Item.Properties();
		return tier.fireResistant() ? properties.fireResistant() : properties;
	}

	public static BotaniaStorageTier tierOf(Block block) {
		return TIERS.get(block);
	}

	public static BarrelBlock barrel(BotaniaStorageTier tier) {
		return BARRELS.get(tier);
	}

	public static ChestBlock chest(BotaniaStorageTier tier) {
		return CHESTS.get(tier);
	}

	public static Collection<BarrelBlock> barrels() {
		return BARRELS.values();
	}

	public static Collection<ChestBlock> chests() {
		return CHESTS.values();
	}

	public static Collection<BlockItem> barrelItems() {
		return BARREL_ITEMS.values();
	}

	public static Collection<BlockItem> chestItems() {
		return CHEST_ITEMS.values();
	}

	public static TankBlock tank(BotaniaStorageTier tier) {
		return TANKS.get(tier);
	}

	public static Collection<TankBlock> tanks() {
		return TANKS.values();
	}

	public static Collection<TankBlockItem> tankItems() {
		return TANK_ITEMS.values();
	}

	private static final class TierStorageConfig extends Config.Server.StorageConfig {
		private final BotaniaStorageTier tier;

		private TierStorageConfig(BotaniaStorageTier tier) {
			super(new ModConfigSpec.Builder(), "Botania " + tier.english(), tier.defaultInventorySlots(), tier.defaultUpgradeSlots());
			this.tier = tier;
		}

		@Override
		public int numberOfInventorySlots() {
			return SophisticatedConfig.storageSlots(tier);
		}

		@Override
		public int numberOfUpgradeSlots() {
			return SophisticatedConfig.storageUpgradeSlots(tier);
		}
	}

	private static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(LibMisc.MOD_ID, path);
	}
}

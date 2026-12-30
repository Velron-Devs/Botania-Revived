package velrondevs.botania.config;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

import org.apache.commons.lang3.tuple.Pair;

import velrondevs.botania.compat.sophisticated.backpack.BotaniaBackpackTier;
import velrondevs.botania.compat.sophisticated.storage.BotaniaStorageTier;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Slot counts of the Sophisticated Backpacks / Storage tiers and the multiplier of Botania's Stack Upgrades, kept in their own files
 * (config/botania/backpacks-stats.toml and config/botania/chests-stats.toml).
 * The defaults are the original values of each tier. The stack upgrade multipliers live in backpacks-stats.toml
 * and apply to both backpacks and chests, since the upgrade item is the same.
 */
public final class BotaniaStatsConfigSpec {
	public static final String BACKPACKS_FILE = "botania/backpacks-stats.toml";
	public static final String CHESTS_FILE = "botania/chests-stats.toml";

	static final int MAX_INVENTORY_SLOTS = 1000;
	static final int MAX_UPGRADE_SLOTS = 10;

	/** Default multiplier of each Botania Stack Upgrade, by tier id. */
	private static final Map<String, Double> STACK_DEFAULTS = new LinkedHashMap<>();
	static {
		STACK_DEFAULTS.put("manasteel", 1_000_000D);
		STACK_DEFAULTS.put("elementium", 2_000_000D);
		STACK_DEFAULTS.put("terrasteel", 3_000_000D);
		STACK_DEFAULTS.put("gaia", 12_000_000_000D);
		STACK_DEFAULTS.put("alfsteel", (double) Integer.MAX_VALUE);
	}

	private BotaniaStatsConfigSpec() {}

	public static final class Backpacks {
		public final Map<String, ModConfigSpec.IntValue> slots = new HashMap<>();
		public final Map<String, ModConfigSpec.IntValue> upgradeSlots = new HashMap<>();
		public final Map<String, ModConfigSpec.DoubleValue> stackMultipliers = new HashMap<>();

		private Backpacks(ModConfigSpec.Builder builder) {
			for (BotaniaBackpackTier tier : BotaniaBackpackTier.values()) {
				builder.push(tier.material());
				slots.put(tier.material(), builder.defineInRange("inventory_slots", tier.defaultSlots(), 1, MAX_INVENTORY_SLOTS));
				upgradeSlots.put(tier.material(), builder.defineInRange("upgrade_slots", tier.defaultUpgradeSlots(), 0, MAX_UPGRADE_SLOTS));
				builder.pop();
			}
			builder.push("stack_upgrades");
			for (Map.Entry<String, Double> entry : STACK_DEFAULTS.entrySet()) {
				builder.push(entry.getKey());
				stackMultipliers.put(entry.getKey(), builder
						.comment("Multiplier of this tier's Stack Upgrade for backpacks and chests. Slots never hold more than 2147483647 items.")
						.defineInRange("stack_multiplier", entry.getValue(), 1.0, Double.MAX_VALUE));
				builder.pop();
			}
			builder.pop();
		}
	}

	public static final class Chests {
		public final Map<BotaniaStorageTier, ModConfigSpec.IntValue> slots = new EnumMap<>(BotaniaStorageTier.class);
		public final Map<BotaniaStorageTier, ModConfigSpec.IntValue> upgradeSlots = new EnumMap<>(BotaniaStorageTier.class);

		private Chests(ModConfigSpec.Builder builder) {
			for (BotaniaStorageTier tier : BotaniaStorageTier.values()) {
				builder.push(tier.id());
				slots.put(tier, builder.defineInRange("inventory_slots", tier.defaultInventorySlots(), 1, MAX_INVENTORY_SLOTS));
				upgradeSlots.put(tier, builder.defineInRange("upgrade_slots", tier.defaultUpgradeSlots(), 0, MAX_UPGRADE_SLOTS));
				builder.pop();
			}
		}
	}

	public static final Backpacks BACKPACKS;
	public static final ModConfigSpec BACKPACKS_SPEC;
	public static final Chests CHESTS;
	public static final ModConfigSpec CHESTS_SPEC;
	static {
		Pair<Backpacks, ModConfigSpec> backpacks = new ModConfigSpec.Builder().configure(Backpacks::new);
		BACKPACKS = backpacks.getLeft();
		BACKPACKS_SPEC = backpacks.getRight();
		Pair<Chests, ModConfigSpec> chests = new ModConfigSpec.Builder().configure(Chests::new);
		CHESTS = chests.getLeft();
		CHESTS_SPEC = chests.getRight();
	}

	public static void setup(ModContainer container) {
		container.registerConfig(ModConfig.Type.COMMON, BACKPACKS_SPEC, BACKPACKS_FILE);
		container.registerConfig(ModConfig.Type.COMMON, CHESTS_SPEC, CHESTS_FILE);
	}

	public static int backpackSlots(String tier) {
		return BotaniaConfigSpec.get(BACKPACKS.slots.get(tier));
	}

	public static int backpackUpgradeSlots(String tier) {
		return BotaniaConfigSpec.get(BACKPACKS.upgradeSlots.get(tier));
	}

	public static int chestSlots(BotaniaStorageTier tier) {
		return BotaniaConfigSpec.get(CHESTS.slots.get(tier));
	}

	public static int chestUpgradeSlots(BotaniaStorageTier tier) {
		return BotaniaConfigSpec.get(CHESTS.upgradeSlots.get(tier));
	}

	/** Default multiplier of the Stack Upgrade of a tier (used as the constructor value of the item). */
	public static double stackMultiplierDefault(String tier) {
		return STACK_DEFAULTS.get(tier);
	}

	/** Current multiplier of the Stack Upgrade of a tier; the default while the config is not loaded yet. */
	public static double stackMultiplier(String tier) {
		return BotaniaConfigSpec.get(BACKPACKS.stackMultipliers.get(tier));
	}

}

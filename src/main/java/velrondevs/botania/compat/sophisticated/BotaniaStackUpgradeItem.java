package velrondevs.botania.compat.sophisticated;

import net.p3pp3rf1y.sophisticatedcore.upgrades.stack.StackUpgradeItem;

public class BotaniaStackUpgradeItem extends StackUpgradeItem {
	private final String tier;

	/** @param tier tier id used in backpacks-stats.toml (stack_upgrades.&lt;tier&gt;.stack_multiplier) */
	public BotaniaStackUpgradeItem(String tier, double defaultMultiplier) {
		super(defaultMultiplier, UpgradeLimits.UNLIMITED);
		this.tier = tier;
	}

	@Override
	public double getStackSizeMultiplier() {
		return SophisticatedConfig.stackMultiplier(tier);
	}
}

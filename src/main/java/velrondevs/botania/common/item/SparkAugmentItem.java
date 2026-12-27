package velrondevs.botania.common.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import velrondevs.botania.api.mana.spark.SparkUpgradeType;
import velrondevs.botania.registry.BotaniaItems;

public class SparkAugmentItem extends Item {
	public final SparkUpgradeType type;

	public SparkAugmentItem(Properties builder, SparkUpgradeType type) {
		super(builder);
		this.type = type;
	}

	public static ItemStack getByType(SparkUpgradeType type) {
		return switch (type) {
			case DOMINANT -> new ItemStack(BotaniaItems.sparkUpgradeDominant);
			case RECESSIVE -> new ItemStack(BotaniaItems.sparkUpgradeRecessive);
			case DISPERSIVE -> new ItemStack(BotaniaItems.sparkUpgradeDispersive);
			case ISOLATED -> new ItemStack(BotaniaItems.sparkUpgradeIsolated);
			default -> ItemStack.EMPTY;
		};
	}

}

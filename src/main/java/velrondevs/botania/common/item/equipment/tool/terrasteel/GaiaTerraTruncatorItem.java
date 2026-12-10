package velrondevs.botania.common.item.equipment.tool.terrasteel;

import velrondevs.botania.registry.BotaniaArmorMaterials;

public class GaiaTerraTruncatorItem extends TerraTruncatorItem {

	private static final int MANA_PER_DAMAGE = 150;

	public GaiaTerraTruncatorItem(Properties props) {
		super(BotaniaArmorMaterials.GAIA_TIER, props);
	}

	@Override
	public int getManaPerDamage() {
		return MANA_PER_DAMAGE;
	}

	@Override
	protected int fellingRange() {
		return BLOCK_RANGE * 2;
	}

	@Override
	protected int fellingSpeed() {
		return super.fellingSpeed() * 2;
	}
}

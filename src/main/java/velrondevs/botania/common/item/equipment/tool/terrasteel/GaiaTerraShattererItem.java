package velrondevs.botania.common.item.equipment.tool.terrasteel;

import velrondevs.botania.registry.BotaniaArmorMaterials;

public class GaiaTerraShattererItem extends TerraShattererItem {

	private static final int MANA_PER_DAMAGE = 150;

	public GaiaTerraShattererItem(Properties props) {
		super(BotaniaArmorMaterials.GAIA_TIER, props);
	}

	@Override
	public int getManaPerDamage() {
		return MANA_PER_DAMAGE;
	}

	@Override
	protected int areaBonus() {
		return 1;
	}
}

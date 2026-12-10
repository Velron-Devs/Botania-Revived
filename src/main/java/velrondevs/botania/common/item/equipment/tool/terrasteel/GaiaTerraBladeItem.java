package velrondevs.botania.common.item.equipment.tool.terrasteel;

import velrondevs.botania.registry.BotaniaArmorMaterials;

public class GaiaTerraBladeItem extends TerraBladeItem {

	private static final int MANA_PER_DAMAGE = 150;

	public GaiaTerraBladeItem(Properties props) {
		super(BotaniaArmorMaterials.GAIA_TIER, props);
	}

	@Override
	public int getManaPerDamage() {
		return MANA_PER_DAMAGE;
	}

	@Override
	protected int burstMana() {
		return 200;
	}

	@Override
	protected boolean burstPierces() {
		return true;
	}
}

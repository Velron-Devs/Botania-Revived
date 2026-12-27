package velrondevs.botania.common.item.equipment.bauble;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import velrondevs.botania.api.BotaniaAPI;
import velrondevs.botania.api.mana.ManaItemHandler;
import velrondevs.botania.common.handler.EquipmentHandler;
import velrondevs.botania.common.helper.EntityHelper;
import velrondevs.botania.registry.BotaniaItems;

@EventBusSubscriber(modid = BotaniaAPI.MODID)
public class RingOfTheMantleItem extends BaubleItem {

	public static final int MANA_COST = 5;
	public static final int HASTE_AMPLIFIER = 0; // Haste 1
	/** Hardness the ring can soften ores down to. */
	public static final float ORE_TARGET_HARDNESS = 3.0f;
	/** Hardness the ring can soften other pickaxe blocks down to (about natural stone). */
	public static final float STONE_TARGET_HARDNESS = 1.5f;
	/** Maximum hardness points removed from a block while mining it with the ring. */
	public static final float MAX_HARDNESS_REDUCTION = 2.0f;

	public RingOfTheMantleItem(Properties props) {
		super(props);
	}

	@Override
	public void onWornTick(ItemStack stack, LivingEntity entity) {
		if (!(entity instanceof Player player) || player.level().isClientSide) {
			return;
		}
		boolean hasMana = ManaItemHandler.instance().requestManaExact(stack, player, MANA_COST, false);
		if (!hasMana) {
			onUnequipped(stack, player);
		} else {
			onEquipped(stack, player);
		}

		if (player.attackAnim == 0.25F) {
			ManaItemHandler.instance().requestManaExact(stack, player, MANA_COST, true);
		}
	}

	@Override
	public void onEquipped(ItemStack stack, LivingEntity living) {
		boolean hasMana = living instanceof Player player
				&& ManaItemHandler.instance().requestManaExact(stack, player, MANA_COST, false);
		if (hasMana) {
			EntityHelper.addStaticEffect(living, MobEffects.DIG_SPEED, HASTE_AMPLIFIER);
		}
	}

	@Override
	public void onUnequipped(ItemStack stack, LivingEntity living) {
		EntityHelper.removeStaticEffect(living, MobEffects.DIG_SPEED, HASTE_AMPLIFIER);
	}

	/**
	 * Softens harder blocks for the wearer by up to 2 points of hardness. Ores are capped at the hardness of typical
	 * stone ores, other pickaxe blocks at the hardness of natural stone. Only blocks that need the correct tool are affected.
	 */
	@SubscribeEvent
	public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
		Player player = event.getEntity();
		BlockState state = event.getState();
		if (!state.requiresCorrectToolForDrops() || !state.is(BlockTags.MINEABLE_WITH_PICKAXE)) {
			return;
		}

		BlockPos pos = event.getPosition().orElse(null);
		if (pos == null) {
			return;
		}
		float hardness = state.getDestroySpeed(player.level(), pos);
		float target = state.is(Tags.Blocks.ORES) ? ORE_TARGET_HARDNESS : STONE_TARGET_HARDNESS;
		if (hardness <= target || EquipmentHandler.findOrEmpty(BotaniaItems.miningRing, player).isEmpty()) {
			return;
		}

		float softened = Math.max(target, hardness - MAX_HARDNESS_REDUCTION);
		event.setNewSpeed(event.getNewSpeed() * hardness / softened);
	}

}

package velrondevs.botania.common.item.brew;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

import org.jetbrains.annotations.NotNull;

import velrondevs.botania.common.entity.EnderEssenceCloudEntity;
import velrondevs.botania.registry.BotaniaSounds;

public class FlaskItem extends VialItem {
	public FlaskItem(Properties properties) {
		super(properties);
	}

	@NotNull
	@Override
	public InteractionResultHolder<ItemStack> use(@NotNull Level level, Player player, @NotNull InteractionHand hand) {
		HitResult hitResult = ProjectileUtil.getHitResultOnViewVector(player,
				e -> !e.isSpectator() && (e.isPickable() || e instanceof EnderEssenceCloudEntity),
				player.entityInteractionRange());
		if (!(hitResult instanceof EntityHitResult entityHitResult)
				|| !(entityHitResult.getEntity() instanceof EnderEssenceCloudEntity cloud)
				|| !player.mayInteract(level, cloud.blockPosition())) {
			return super.use(level, player, hand);
		}

		ItemStack stackInHand = player.getItemInHand(hand);
		player.playSound(BotaniaSounds.enderEssenceFill, 1, 1);
		player.awardStat(Stats.ITEM_USED.get(stackInHand.getItem()));
		level.gameEvent(player, GameEvent.FLUID_PICKUP, cloud.position());
		if (player instanceof ServerPlayer serverPlayer) {
			CriteriaTriggers.PLAYER_INTERACTED_WITH_ENTITY.trigger(serverPlayer, stackInHand, cloud);
		}

		ItemStack filled = ItemUtils.createFilledResult(stackInHand, player, cloud.getBottledItem());
		cloud.discard();
		return InteractionResultHolder.sidedSuccess(filled, level.isClientSide);
	}
}

package velrondevs.botania.common.item.material;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.NotNull;

import velrondevs.botania.common.entity.EnderEssenceFlaskEntity;
import velrondevs.botania.registry.BotaniaSounds;

public class ThrowableEnderEssenceItem extends Item implements ProjectileItem {
	public ThrowableEnderEssenceItem(Properties properties) {
		super(properties);
	}

	@NotNull
	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, @NotNull InteractionHand hand) {
		level.playSound(null, player.getX(), player.getY(), player.getZ(), BotaniaSounds.enderEssenceThrow,
				SoundSource.PLAYERS, 0.5F, 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
		ItemStack stack = player.getItemInHand(hand);
		if (!level.isClientSide) {
			EnderEssenceFlaskEntity flask = new EnderEssenceFlaskEntity(player, level);
			flask.shootFromRotation(player, player.getXRot(), player.getYRot(), 0, 1.5f, 1);
			level.addFreshEntity(flask);
		}
		player.awardStat(Stats.ITEM_USED.get(this));
		stack.consume(1, player);
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
	}

	@NotNull
	@Override
	public Projectile asProjectile(@NotNull Level level, Position pos, @NotNull ItemStack stack, @NotNull Direction direction) {
		return new EnderEssenceFlaskEntity(pos.x(), pos.y(), pos.z(), level);
	}
}

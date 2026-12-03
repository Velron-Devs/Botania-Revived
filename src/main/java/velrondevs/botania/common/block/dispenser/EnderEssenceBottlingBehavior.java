package velrondevs.botania.common.block.dispenser;

import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.core.dispenser.OptionalDispenseItemBehavior;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;

import org.jetbrains.annotations.NotNull;

import velrondevs.botania.common.entity.EnderEssenceCloudEntity;
import velrondevs.botania.registry.BotaniaSounds;

public class EnderEssenceBottlingBehavior extends OptionalDispenseItemBehavior {
	private final DispenseItemBehavior parent;

	public EnderEssenceBottlingBehavior(DispenseItemBehavior parent) {
		this.parent = parent;
	}

	@NotNull
	@Override
	protected ItemStack execute(BlockSource source, @NotNull ItemStack stack) {
		BlockPos blockPos = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
		var clouds = source.level().getEntitiesOfClass(EnderEssenceCloudEntity.class, new AABB(blockPos), EntitySelector.ENTITY_STILL_ALIVE);
		if (!clouds.isEmpty()) {
			EnderEssenceCloudEntity cloud = clouds.get(0);
			ItemStack bottled = cloud.getBottledItem();
			if (!bottled.isEmpty()) {
				source.level().playSound(null, blockPos, BotaniaSounds.enderEssenceFill, SoundSource.BLOCKS, 1, 1);
				source.level().gameEvent(null, GameEvent.FLUID_PICKUP, source.pos());
				cloud.discard();
				setSuccess(true);
				return consumeWithRemainder(source, stack, bottled);
			}
		}
		setSuccess(false);
		return parent.dispense(source, stack);
	}
}

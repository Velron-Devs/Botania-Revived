package velrondevs.botania.common.block.flower.functional;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import velrondevs.botania.api.block_entity.RadiusDescriptor;
import velrondevs.botania.api.block_entity.SpecialFlowerBlockEntity;
import velrondevs.botania.registry.BotaniaFlowerBlocks;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Miscellaneous flower: it does not use mana and does not bind to a mana pool, it only suppresses the effects of
 * other flowers around it. A redstone signal disables it.
 */
public class SolegnoliaBlockEntity extends SpecialFlowerBlockEntity {
	private static final double RANGE = 5;
	private static final double RANGE_MINI = 1;

	private static final Set<SolegnoliaBlockEntity> clientFlowers = Collections.newSetFromMap(new WeakHashMap<>());
	private static final Set<SolegnoliaBlockEntity> serverFlowers = Collections.newSetFromMap(new WeakHashMap<>());

	private boolean added = false;
	private boolean disabled = false;

	protected SolegnoliaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	public SolegnoliaBlockEntity(BlockPos pos, BlockState state) {
		this(BotaniaFlowerBlocks.SOLEGNOLIA, pos, state);
	}

	@Override
	public void tickFlower() {
		super.tickFlower();

		disabled = getLevel().hasNeighborSignal(getBlockPos());
		if (!added) {
			if (getLevel().isClientSide()) {
				clientFlowers.add(this);
			} else {
				serverFlowers.add(this);
			}
			added = true;
		}
	}

	@Override
	public void setRemoved() {
		super.setRemoved();
		if (getLevel() != null && getLevel().isClientSide()) {
			clientFlowers.remove(this);
		} else {
			serverFlowers.remove(this);
		}
		added = false;
	}

	public static boolean hasSolegnoliaAround(Entity e) {
		for (var flower : e.level().isClientSide() ? clientFlowers : serverFlowers) {
			if (!flower.disabled && flower.getLevel() == e.level()
					&& flower.getEffectivePos().distToCenterSqr(e.getX(), e.getY(), e.getZ())
							<= flower.getRange() * flower.getRange()) {
				return true;
			}
		}
		return false;
	}

	public double getRange() {
		return RANGE;
	}

	@Override
	public RadiusDescriptor getRadius() {
		return new RadiusDescriptor.Circle(getEffectivePos(), getRange());
	}

	public static class Mini extends SolegnoliaBlockEntity {
		public Mini(BlockPos pos, BlockState state) {
			super(BotaniaFlowerBlocks.SOLEGNOLIA_CHIBI, pos, state);
		}

		@Override
		public double getRange() {
			return RANGE_MINI;
		}
	}

}

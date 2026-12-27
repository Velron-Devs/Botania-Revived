package velrondevs.botania.common.block.flower.functional;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import velrondevs.botania.api.block.ExoflameHeatable;
import velrondevs.botania.api.block_entity.FunctionalFlowerBlockEntity;
import velrondevs.botania.api.block_entity.RadiusDescriptor;
import velrondevs.botania.registry.BotaniaFlowerBlocks;
import velrondevs.botania.xplat.XplatAbstractions;

public class ExoflameBlockEntity extends FunctionalFlowerBlockEntity {
	private static final int RANGE = 5;
	private static final int RANGE_Y = 2;
	/** Mana for each burn time extension of a furnace (was 300 when the cook speed boost was free). */
	private static final int BURN_COST = 100;
	/** Mana for each cook time boost applied to a furnace. */
	private static final int BOOST_COST = 5;

	public ExoflameBlockEntity(BlockPos pos, BlockState state) {
		super(BotaniaFlowerBlocks.EXOFLAME, pos, state);
	}

	@Override
	public void tickFlower() {
		super.tickFlower();

		if (getLevel().isClientSide() || getMana() <= 2) {
			return;
		}

		boolean did = false;

		for (BlockPos pos : BlockPos.betweenClosed(getEffectivePos().offset(-RANGE, -RANGE_Y, -RANGE),
				getEffectivePos().offset(RANGE, RANGE_Y, RANGE))) {
			BlockEntity tile = getLevel().getBlockEntity(pos);
			if (tile != null) {
				ExoflameHeatable heatable = XplatAbstractions.INSTANCE.findExoflameHeatable(getLevel(), pos, getLevel().getBlockState(pos), tile);
				if (heatable != null) {
					if (heatable.canSmelt() && getMana() >= BOOST_COST) {
						if (heatable.getBurnTime() < 2 && getMana() >= BURN_COST) {
							heatable.boostBurnTime();
							addMana(-BURN_COST);
							did = true;
						}

						if (ticksExisted % 2 == 0 && heatable.getBurnTime() >= 2 && getMana() >= BOOST_COST) {
							heatable.boostCookTime();
							addMana(-BOOST_COST);
							did = true;
						}

						if (getMana() <= 0) {
							break;
						}
					}
				}
			}
		}
		if (did) {
			sync();
		}
	}

	@Override
	public RadiusDescriptor getRadius() {
		return RadiusDescriptor.Rectangle.square(getEffectivePos(), RANGE);
	}

	@Override
	public int getMaxMana() {
		return 300;
	}

	@Override
	public int getColor() {
		return 0x661600;
	}

}

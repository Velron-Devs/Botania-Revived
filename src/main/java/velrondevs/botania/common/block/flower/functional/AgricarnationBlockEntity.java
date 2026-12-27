package velrondevs.botania.common.block.flower.functional;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import velrondevs.botania.api.block_entity.FunctionalFlowerBlockEntity;
import velrondevs.botania.api.block_entity.RadiusDescriptor;
import velrondevs.botania.common.lib.BotaniaTags;
import velrondevs.botania.mixin.GrowingPlantBodyBlockMixin;
import velrondevs.botania.registry.BotaniaFlowerBlocks;
import velrondevs.botania.registry.BotaniaSounds;
import velrondevs.botania.xplat.BotaniaConfig;

public class AgricarnationBlockEntity extends FunctionalFlowerBlockEntity {
	private static final int RANGE = 5;
	private static final int RANGE_MINI = 2;
	/** Attempts per cycle: regular covers (11/5)^2, about 5 times the area of the petite one. */
	private static final int ATTEMPTS = 5;
	private static final int ATTEMPTS_MINI = 1;
	private static final int MANA_COST = 5;
	private static final float BONEMEAL_SUCCESS_CHANCE = 0.5f;

	protected AgricarnationBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	public AgricarnationBlockEntity(BlockPos pos, BlockState state) {
		this(BotaniaFlowerBlocks.AGRICARNATION, pos, state);
	}

	@Override
	public void tickFlower() {
		super.tickFlower();

		if (!(getLevel() instanceof ServerLevel serverLevel)) {
			return;
		}

		if (ticksExisted % 200 == 0) {
			sync();
		}

		if (ticksExisted % 6 == 0 && redstoneSignal == 0) {
			int range = getRange();
			for (int attempt = 0; attempt < getNumAttempts() && getMana() > MANA_COST; attempt++) {
				tryGrowColumn(serverLevel, range);
			}
		}
	}

	private void tryGrowColumn(ServerLevel serverLevel, int range) {
		{
			int x = getEffectivePos().getX() + serverLevel.getRandom().nextInt(range * 2 + 1) - range;
			int z = getEffectivePos().getZ() + serverLevel.getRandom().nextInt(range * 2 + 1) - range;

			for (int i = 4; i > -2; i--) {
				int y = getEffectivePos().getY() + i;
				BlockPos pos = new BlockPos(x, y, z);
				BlockState state = serverLevel.getBlockState(pos);
				if (state.isAir()) {
					continue;
				}

				Block block = state.getBlock();
				if (block instanceof GrowingPlantBodyBlock) {
					var headPos = ((GrowingPlantBodyBlockMixin) block).botania_getHeadPos(serverLevel, pos, block);
					if (headPos.isPresent()) {
						pos = headPos.get();
					}
				}

				if (isPlant(serverLevel, pos, state, block) && getMana() > MANA_COST) {
					addMana(-MANA_COST);
					if (state.is(BotaniaTags.Blocks.AGRICARNATION_APPLY_BONEMEAL)
							&& block instanceof BonemealableBlock bonemealableBlock
							&& bonemealableBlock.isValidBonemealTarget(serverLevel, pos, state)) {
						if (serverLevel.getRandom().nextFloat() < BONEMEAL_SUCCESS_CHANCE
								&& bonemealableBlock.isBonemealSuccess(serverLevel, serverLevel.getRandom(), pos, state)) {
							bonemealableBlock.performBonemeal(serverLevel, serverLevel.getRandom(), pos, state);
						}
					} else {
						state.randomTick(serverLevel, pos, serverLevel.getRandom());
					}
					if (BotaniaConfig.common().blockBreakParticles()) {
						serverLevel.levelEvent(LevelEvent.PARTICLES_AND_SOUND_PLANT_GROWTH, pos, 6 + serverLevel.getRandom().nextInt(4));
					}
					serverLevel.playSound(null, x, y, z, BotaniaSounds.agricarnation, SoundSource.BLOCKS, 1F, 0.5F + (float) Math.random() * 0.5F);

					break;
				}
			}
		}
	}

	@Override
	public boolean acceptsRedstone() {
		return true;
	}

	private boolean isPlant(Level level, BlockPos pos, BlockState state, Block block) {
		if (state.is(BotaniaTags.Blocks.AGRICARNATION_GROWTH_EXCLUDED)

				|| (block instanceof SpreadingSnowyBlock || block instanceof NyliumBlock)
						&& !state.is(BotaniaTags.Blocks.AGRICARNATION_GROWTH_CANDIDATE)) {
			return false;
		}

		// Sugar cane and cactus grow through random ticks but are not bushes, so they are accepted explicitly.
		if (block instanceof SugarCaneBlock || block instanceof CactusBlock) {
			return state.isRandomlyTicking();
		}

		boolean couldApplyBonemeal = block instanceof BonemealableBlock bonemealableBlock
				&& bonemealableBlock.isValidBonemealTarget(level, pos, state);

		boolean isTargetCandidate = couldApplyBonemeal
				|| block instanceof VegetationBlock
				|| state.is(BotaniaTags.Blocks.AGRICARNATION_GROWTH_CANDIDATE);
		boolean acceptsGrowthBoost = state.isRandomlyTicking()
				|| couldApplyBonemeal && state.is(BotaniaTags.Blocks.AGRICARNATION_APPLY_BONEMEAL);

		return isTargetCandidate && acceptsGrowthBoost;

	}

	@Override
	public int getColor() {
		return 0x8EF828;
	}

	@Override
	public int getMaxMana() {
		return 200;
	}

	public int getRange() {
		return RANGE;
	}

	public int getNumAttempts() {
		return ATTEMPTS;
	}

	@Override
	public RadiusDescriptor getRadius() {
		return RadiusDescriptor.Rectangle.square(getEffectivePos(), getRange());
	}

	public static class Mini extends AgricarnationBlockEntity {
		public Mini(BlockPos pos, BlockState state) {
			super(BotaniaFlowerBlocks.AGRICARNATION_CHIBI, pos, state);
		}

		@Override
		public int getRange() {
			return RANGE_MINI;
		}

		@Override
		public int getNumAttempts() {
			return ATTEMPTS_MINI;
		}
	}

}

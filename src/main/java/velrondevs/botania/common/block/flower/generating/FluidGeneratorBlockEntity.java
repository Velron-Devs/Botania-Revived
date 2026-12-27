package velrondevs.botania.common.block.flower.generating;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

import velrondevs.botania.api.block_entity.GeneratingFlowerBlockEntity;
import velrondevs.botania.api.block_entity.RadiusDescriptor;
import velrondevs.botania.client.fx.WispParticleData;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public abstract class FluidGeneratorBlockEntity extends GeneratingFlowerBlockEntity {
	private static final String TAG_BURN_TIME = "burnTime";
	public static final String TAG_COOLDOWN = "cooldown";

	private static final BlockPos[] OFFSETS = { new BlockPos(0, 0, 1), new BlockPos(0, 0, -1), new BlockPos(1, 0, 0), new BlockPos(-1, 0, 0), new BlockPos(-1, 0, 1), new BlockPos(-1, 0, -1), new BlockPos(1, 0, 1), new BlockPos(1, 0, -1) };

	public static final int DECAY_TIME = 72000;
	protected int burnTime, cooldown;
	private final TagKey<Fluid> consumedFluid;
	private final int startBurnTime, manaPerTick;

	protected FluidGeneratorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, TagKey<Fluid> consumedFluid, int startBurnTime, int manaPerTick) {
		super(type, pos, state);
		this.consumedFluid = consumedFluid;
		this.startBurnTime = startBurnTime;
		this.manaPerTick = manaPerTick;
	}

	@Override
	public void tickFlower() {
		super.tickFlower();

		if (burnTime == 0 && cooldown > 0) {
			cooldown--;
			for (int i = 0; i < 3; i++) {
				WispParticleData data = WispParticleData.wisp((float) Math.random() / 6, 0.1F, 0.1F, 0.1F, 1);
				emitParticle(data, 0.5 + Math.random() * 0.2 - 0.1, 0.5 + Math.random() * 0.2 - 0.1, 0.5 + Math.random() * 0.2 - 0.1, 0, (float) Math.random() / 30, 0);
			}
		}

		if (!getLevel().isClientSide()) {
			if (burnTime > 0 && ticksExisted % getGenerationDelay() == 0) {
				addMana(manaPerTick);
				sync();
			}
		}

		if (burnTime == 0) {
			if (getMana() < getMaxMana() && !getLevel().isClientSide()) {
				List<BlockPos> offsets = Arrays.asList(OFFSETS);
				Collections.shuffle(offsets);

				for (BlockPos offset : offsets) {
					BlockPos pos = getEffectivePos().offset(offset);

					BlockState bstate = getLevel().getBlockState(pos);
					FluidState fstate = getLevel().getFluidState(pos);
					if (fstate.is(consumedFluid) && fstate.isSource()) {
						// A source that would be re-formed after removal (infinite source) is not consumed, only drunk from.
						// Any other source is picked up, and skipped when it can not be picked up.
						if (!isInfiniteSource((ServerLevel) getLevel(), pos, fstate)) {
							if (bstate.getBlock() instanceof BucketPickup bucketPickup) {
								if (bucketPickup.pickupBlock(null, getLevel(), pos, bstate).isEmpty()) {
									continue;
								}
							} else {
								getLevel().setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
							}
							getLevel().gameEvent(null, GameEvent.FLUID_PICKUP, pos);
						}

						if (cooldown == 0) {
							burnTime += startBurnTime;
							cooldown = getCooldownTime(true);
							getLevel().gameEvent(null, GameEvent.BLOCK_ACTIVATE, getBlockPos());
						} else {
							cooldown = getCooldownTime(false);
						}

						setChanged();
						sync();
						playSound();
						break;
					}
				}
			}
		} else {
			if (getLevel().getRandom().nextInt(8) == 0) {
				doBurnParticles();
			}
			burnTime--;
			if (burnTime == 0) {
				getLevel().gameEvent(null, GameEvent.BLOCK_DEACTIVATE, getBlockPos());
				setChanged();
				sync();
			}
		}
	}

	/**
	 * Vanilla infinite source rule: at least two horizontally adjacent sources of the same fluid and a solid block
	 * or a source of the same fluid below, with source conversion enabled for that fluid by the game rules.
	 */
	private static boolean isInfiniteSource(ServerLevel level, BlockPos pos, FluidState fluidState) {
		Fluid fluid = fluidState.getType();
		boolean conversion;
		if (fluid.isSame(Fluids.WATER)) {
			conversion = level.getGameRules().get(GameRules.WATER_SOURCE_CONVERSION);
		} else if (fluid.isSame(Fluids.LAVA)) {
			conversion = level.getGameRules().get(GameRules.LAVA_SOURCE_CONVERSION);
		} else {
			conversion = false;
		}
		if (!conversion) {
			return false;
		}

		int neighbourSources = 0;
		for (Direction dir : Direction.Plane.HORIZONTAL) {
			FluidState side = level.getFluidState(pos.relative(dir));
			if (side.getType().isSame(fluid) && side.isSource()) {
				neighbourSources++;
			}
		}
		if (neighbourSources < 2) {
			return false;
		}

		BlockPos belowPos = pos.below();
		BlockState below = level.getBlockState(belowPos);
		FluidState belowFluid = below.getFluidState();
		return below.isSolid() || (belowFluid.getType().isSame(fluid) && belowFluid.isSource());
	}

	public int getBurnTimeLeft() {
		return burnTime;
	}

	public int getCooldown() {
		return cooldown;
	}

	public abstract int getCooldownTime(boolean finishedPrevious);

	public int getGenerationDelay() {
		return 1;
	}

	public abstract void doBurnParticles();

	public abstract void playSound();

	@Override
	public void writeToPacketNBT(CompoundTag cmp, HolderLookup.Provider registries) {
		super.writeToPacketNBT(cmp, registries);

		cmp.putInt(TAG_BURN_TIME, burnTime);
		cmp.putInt(TAG_COOLDOWN, cooldown);
	}

	@Override
	public void readFromPacketNBT(CompoundTag cmp, HolderLookup.Provider registries) {
		super.readFromPacketNBT(cmp, registries);

		burnTime = cmp.getIntOr(TAG_BURN_TIME, 0);
		cooldown = cmp.getIntOr(TAG_COOLDOWN, 0);
	}

	@Override
	public RadiusDescriptor getRadius() {
		return RadiusDescriptor.Rectangle.square(getEffectivePos(), 1);
	}
}

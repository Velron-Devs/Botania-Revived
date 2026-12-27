package velrondevs.botania.common.block;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.minecraft.world.level.block.state.pattern.BlockPatternBuilder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.loot.LootTable;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import velrondevs.botania.common.lib.BotaniaTags;
import velrondevs.botania.mixin.MobAccessor;

import static velrondevs.botania.common.lib.ResourceLocationHelper.prefix;

public class FelPumpkinBlock extends BotaniaBlock {
	private static final ResourceKey<LootTable> LOOT_TABLE = ResourceKey.create(Registries.LOOT_TABLE, prefix("fel_blaze"));

	@Nullable
	private BlockPattern felBlazeFull;

	public FelPumpkinBlock(Properties builder) {
		super(builder);
		registerDefaultState(defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(BlockStateProperties.HORIZONTAL_FACING);
	}

	@Override
	public void onPlace(BlockState state, Level world, BlockPos pos, BlockState oldState, boolean isMoving) {
		super.onPlace(state, world, pos, oldState, isMoving);

		if (!world.isClientSide() && !oldState.is(state.getBlock())) {
			trySpawnBlaze(world, pos);
		}
	}

	// Works like snow golem spawning: the pumpkin and the two base blocks form a straight line of 3 blocks that can be
	// vertical (pumpkin on top or, upside down, at the bottom) or horizontal along either axis.
	private void trySpawnBlaze(Level world, BlockPos pos) {
		BlockPattern.BlockPatternMatch match = getOrCreateFelBlazeFull().find(world, pos);
		if (match == null) {
			return;
		}

		BlockPos spawnPos = match.getBlock(0, 2, 0).getPos();
		clearPatternBlocks(world, match);

		Blaze blaze = EntityType.BLAZE.create(world, EntitySpawnReason.EVENT);
		if (blaze == null) {
			return;
		}
		blaze.snapTo(spawnPos.getX() + 0.5D, spawnPos.getY() + 0.05D, spawnPos.getZ() + 0.5D, 0.0F, 0.0F);
		blaze.setPersistenceRequired();
		((MobAccessor) blaze).setLootTable(java.util.Optional.of(LOOT_TABLE));
		blaze.finalizeSpawn((ServerLevelAccessor) world, ((ServerLevelAccessor) world).getCurrentDifficultyAt(spawnPos), EntitySpawnReason.EVENT, null);
		world.addFreshEntity(blaze);

		for (ServerPlayer player : world.getEntitiesOfClass(ServerPlayer.class, blaze.getBoundingBox().inflate(5.0))) {
			CriteriaTriggers.SUMMONED_ENTITY.trigger(player, blaze);
		}

		updatePatternBlocks(world, match);
	}

	private static void clearPatternBlocks(Level world, BlockPattern.BlockPatternMatch match) {
		for (int i = 0; i < match.getWidth(); i++) {
			for (int j = 0; j < match.getHeight(); j++) {
				BlockInWorld block = match.getBlock(i, j, 0);
				world.setBlock(block.getPos(), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
				world.levelEvent(2001, block.getPos(), Block.getId(block.getState()));
			}
		}
	}

	private static void updatePatternBlocks(Level world, BlockPattern.BlockPatternMatch match) {
		for (int i = 0; i < match.getWidth(); i++) {
			for (int j = 0; j < match.getHeight(); j++) {
				BlockInWorld block = match.getBlock(i, j, 0);
				world.updateNeighborsAt(block.getPos(), Blocks.AIR);
			}
		}
	}

	private BlockPattern getOrCreateFelBlazeFull() {
		if (felBlazeFull == null) {
			felBlazeFull = BlockPatternBuilder.start()
					.aisle("^", "#", "#")
					.where('^', BlockInWorld.hasState(state -> state.is(this)))
					.where('#', BlockInWorld.hasState(state -> state.is(BotaniaTags.Blocks.FEL_BLAZE_BASE)))
					.build();
		}
		return felBlazeFull;
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, context.getHorizontalDirection().getOpposite());
	}

	@NotNull
	@Override
	public BlockState mirror(@NotNull BlockState state, Mirror mirror) {
		return state.setValue(BlockStateProperties.HORIZONTAL_FACING, mirror.mirror(state.getValue(BlockStateProperties.HORIZONTAL_FACING)));
	}

	@NotNull
	@Override
	public BlockState rotate(@NotNull BlockState state, Rotation rot) {
		return state.setValue(BlockStateProperties.HORIZONTAL_FACING, rot.rotate(state.getValue(BlockStateProperties.HORIZONTAL_FACING)));
	}
}

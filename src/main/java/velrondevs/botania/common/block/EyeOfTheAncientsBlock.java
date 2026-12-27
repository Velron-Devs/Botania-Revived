package velrondevs.botania.common.block;

import net.minecraft.core.Direction;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import velrondevs.botania.common.block.block_entity.EyeOfTheAncientsBlockEntity;
import velrondevs.botania.registry.BotaniaBlockEntities;

public class EyeOfTheAncientsBlock extends BotaniaWaterloggedBlock implements EntityBlock {

	private static final VoxelShape SHAPE = box(4, 4, 4, 12, 12, 12);

	public EyeOfTheAncientsBlock(Properties builder) {
		super(builder);
	}

	@NotNull
	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext ctx) {
		return SHAPE;
	}

	@Override
	public boolean hasAnalogOutputSignal(BlockState state) {
		return true;
	}

	@Override
	public int getAnalogOutputSignal(BlockState state, Level world, BlockPos pos, Direction direction) {
		return world.getBlockEntity(pos) instanceof EyeOfTheAncientsBlockEntity eye
				? Math.min(15, Math.max(0, eye.entities - 1))
				: 0;
	}

	@NotNull
	@Override
	protected InteractionResult useWithoutItem(@NotNull BlockState state, Level level, @NotNull BlockPos pos, @NotNull Player player, @NotNull BlockHitResult hit) {
		if (!(level.getBlockEntity(pos) instanceof EyeOfTheAncientsBlockEntity eye)) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide()) {
			EyeOfTheAncientsBlockEntity.AnimalMode mode = eye.cycleMode();
			if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
				serverPlayer.sendSystemMessage(Component.translatable("botaniamisc.eye_of_the_ancients." + mode.getSerializedName()), true);
			}
		}
		return InteractionResult.SUCCESS;
	}

	@NotNull
	@Override
	public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
		return new EyeOfTheAncientsBlockEntity(pos, state);
	}

	@Nullable
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		if (!level.isClientSide()) {
			return createTickerHelper(type, BotaniaBlockEntities.FOREST_EYE, EyeOfTheAncientsBlockEntity::serverTick);
		}
		return null;
	}
}

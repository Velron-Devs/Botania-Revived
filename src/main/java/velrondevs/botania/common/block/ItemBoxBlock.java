package velrondevs.botania.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import org.jetbrains.annotations.NotNull;

import velrondevs.botania.client.gui.bag.RuneBoxContainer;
import velrondevs.botania.common.block.block_entity.FlowerBoxBlockEntity;
import velrondevs.botania.common.block.block_entity.ItemBoxBlockEntity;
import velrondevs.botania.common.block.block_entity.PetalBoxBlockEntity;
import velrondevs.botania.common.block.block_entity.RuneBoxBlockEntity;
import velrondevs.botania.xplat.XplatAbstractions;

public class ItemBoxBlock extends BotaniaWaterloggedBlock implements EntityBlock {

	private static final VoxelShape SHAPE = box(1, 0, 1, 15, 12, 15);

	private final ItemBoxKind kind;

	public ItemBoxBlock(ItemBoxKind kind, Properties builder) {
		super(builder);
		this.kind = kind;
	}

	@NotNull
	@Override
	protected InteractionResult useWithoutItem(@NotNull BlockState state, Level level, @NotNull BlockPos pos, @NotNull Player player, @NotNull BlockHitResult hit) {
		if (!(level.getBlockEntity(pos) instanceof ItemBoxBlockEntity box)) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide) {
			XplatAbstractions.INSTANCE.openMenu((ServerPlayer) player, new MenuProvider() {
				@Override
				public Component getDisplayName() {
					return ItemBoxBlock.this.getName();
				}

				@Override
				public AbstractContainerMenu createMenu(int syncId, Inventory inv, Player player) {
					return new RuneBoxContainer(kind, syncId, inv, box.getItemHandler(), ContainerLevelAccess.create(level, pos));
				}
			}, buf -> {});
		}
		return InteractionResult.sidedSuccess(level.isClientSide());
	}

	@NotNull
	@Override
	public VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter world, @NotNull BlockPos pos, @NotNull CollisionContext ctx) {
		return SHAPE;
	}

	@NotNull
	@Override
	public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
		return switch (kind) {
			case RUNE -> new RuneBoxBlockEntity(pos, state);
			case FLOWER -> new FlowerBoxBlockEntity(pos, state);
			case PETAL -> new PetalBoxBlockEntity(pos, state);
		};
	}

	@Override
	public boolean hasAnalogOutputSignal(@NotNull BlockState state) {
		return true;
	}

	@Override
	public int getAnalogOutputSignal(@NotNull BlockState state, Level world, @NotNull BlockPos pos) {
		return world.getBlockEntity(pos) instanceof ItemBoxBlockEntity box
				? AbstractContainerMenu.getRedstoneSignalFromContainer(box.getItemHandler())
				: 0;
	}

	// Creative players get the box back too when it still holds items
	@NotNull
	@Override
	public BlockState playerWillDestroy(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull Player player) {
		if (!level.isClientSide && player.isCreative() && level.getBlockEntity(pos) instanceof ItemBoxBlockEntity box && !box.getItemHandler().isEmpty()) {
			ItemStack stack = new ItemStack(this);
			stack.applyComponents(box.collectComponents());
			ItemEntity drop = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack);
			drop.setDefaultPickUpDelay();
			level.addFreshEntity(drop);
		}
		return super.playerWillDestroy(level, pos, state, player);
	}

	@Override
	public void onRemove(@NotNull BlockState state, @NotNull Level world, @NotNull BlockPos pos, @NotNull BlockState newState, boolean isMoving) {
		boolean removed = !state.is(newState.getBlock());
		super.onRemove(state, world, pos, newState, isMoving);
		if (removed) {
			world.updateNeighbourForOutputSignal(pos, this);
		}
	}
}

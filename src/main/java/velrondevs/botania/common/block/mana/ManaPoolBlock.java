package velrondevs.botania.common.block.mana;

import java.util.function.Consumer;

import net.minecraft.world.item.component.TooltipDisplay;

import net.minecraft.world.entity.InsideBlockEffectApplier;

import net.minecraft.core.Direction;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteractions;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import velrondevs.botania.api.state.BotaniaStateProperties.OptionalDyeColor;
import velrondevs.botania.common.block.BotaniaWaterloggedBlock;
import velrondevs.botania.common.block.block_entity.mana.ManaPoolBlockEntity;
import velrondevs.botania.common.block.decor.BotaniaMushroomBlock;
import velrondevs.botania.common.entity.ManaBurstEntity;
import velrondevs.botania.common.item.material.MysticalPetalItem;
import velrondevs.botania.registry.BotaniaBlockEntities;

import java.util.List;
import java.util.Optional;

import static velrondevs.botania.api.state.BotaniaStateProperties.OPTIONAL_DYE_COLOR;

public class ManaPoolBlock extends BotaniaWaterloggedBlock implements EntityBlock {
	private static final VoxelShape NORMAL_SHAPE;
	private static final VoxelShape DILUTED_SHAPE;
	private static final VoxelShape CREATIVE_SHAPE;
	private static final VoxelShape NORMAL_SHAPE_INTERACT;
	private static final VoxelShape DILUTED_SHAPE_INTERACT;
	private static final VoxelShape CREATIVE_SHAPE_INTERACT;
	static {
		NORMAL_SHAPE_INTERACT = box(0, 0, 0, 16, 8, 16);
		DILUTED_SHAPE_INTERACT = box(0, 0, 0, 16, 6, 16);
		CREATIVE_SHAPE_INTERACT = box(0, 0, 0, 16, 10, 16);

		VoxelShape cutout = box(2, 2, 2, 14, 16, 14);
		VoxelShape dilutedCutout = box(1, 1, 1, 15, 6, 15);

		NORMAL_SHAPE = Shapes.join(NORMAL_SHAPE_INTERACT, cutout, BooleanOp.ONLY_FIRST);
		DILUTED_SHAPE = Shapes.join(DILUTED_SHAPE_INTERACT, dilutedCutout, BooleanOp.ONLY_FIRST);
		CREATIVE_SHAPE = Shapes.join(CREATIVE_SHAPE_INTERACT, cutout, BooleanOp.ONLY_FIRST);
	}

	public enum Variant {
		DEFAULT,
		CREATIVE,
		DILUTED,
		FABULOUS
	}

	public final Variant variant;

	public ManaPoolBlock(Variant v, Properties builder) {
		super(builder);
		this.variant = v;
		registerDefaultState(defaultBlockState().setValue(OPTIONAL_DYE_COLOR, OptionalDyeColor.NONE));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(OPTIONAL_DYE_COLOR);
	}

	/**
	 * Dyed mana pool items keep their color in the vanilla {@code minecraft:block_state} item component, which is
	 * applied to the placed block.
	 *
	 * @return the dye color stored on a mana pool item, if any
	 */
	public static Optional<DyeColor> getItemColor(ItemStack stack) {
		BlockItemStateProperties props = stack.get(DataComponents.BLOCK_STATE);
		if (props == null) {
			return Optional.empty();
		}
		OptionalDyeColor color = props.get(OPTIONAL_DYE_COLOR);
		return color == null ? Optional.empty() : color.toDyeColor();
	}

	/**
	 * Sets (or with an empty optional, clears) the dye color stored on a mana pool item stack.
	 */
	public static void setItemColor(ItemStack stack, Optional<DyeColor> color) {
		BlockItemStateProperties props = stack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY);
		if (color.isPresent()) {
			stack.set(DataComponents.BLOCK_STATE, props.with(OPTIONAL_DYE_COLOR, OptionalDyeColor.fromDyeColor(color.get())));
		} else if (props.get(OPTIONAL_DYE_COLOR) != null) {
			// there is no way to remove a single property from the component, so rebuild it without the color
			BlockItemStateProperties cleaned = BlockItemStateProperties.EMPTY;
			for (var entry : props.properties().entrySet()) {
				if (!entry.getKey().equals(OPTIONAL_DYE_COLOR.getName())) {
					cleaned = withRaw(cleaned, entry.getKey(), entry.getValue());
				}
			}
			if (cleaned.isEmpty()) {
				stack.remove(DataComponents.BLOCK_STATE);
			} else {
				stack.set(DataComponents.BLOCK_STATE, cleaned);
			}
		}
	}

	private static BlockItemStateProperties withRaw(BlockItemStateProperties props, String name, String value) {
		java.util.Map<String, String> map = new java.util.HashMap<>(props.properties());
		map.put(name, value);
		return new BlockItemStateProperties(map);
	}

	/**
	 * Washing a dyed mana pool item in a water cauldron removes the dye (costs one level of water).
	 */
	public static void registerCauldronWash(Block... pools) {
		for (Block pool : pools) {
			CauldronInteractions.WATER.put(pool.asItem(), (state, level, pos, player, hand, stack) -> {
				if (getItemColor(stack).isEmpty()) {
					return InteractionResult.TRY_WITH_EMPTY_HAND;
				}
				if (!level.isClientSide()) {
					ItemStack washed = stack.copyWithCount(1);
					setItemColor(washed, Optional.empty());
					player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, washed, false));
					player.awardStat(Stats.CLEAN_SHULKER_BOX);
					LayeredCauldronBlock.lowerFillLevel(state, level, pos);
				}
				return InteractionResult.SUCCESS;
			});
		}
	}

	public void appendHoverText(ItemStack stack, Item.TooltipContext world, TooltipDisplay tooltipDisplay, Consumer<Component> tooltip, TooltipFlag flag) {
		if (variant == ManaPoolBlock.Variant.CREATIVE) {
			for (int i = 0; i < 2; i++) {
				tooltip.accept(Component.translatable("botaniamisc.creativePool" + i).withStyle(ChatFormatting.GRAY));
			}
		}
	}

	@NotNull
	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext ctx) {
		return switch (this.variant) {
			case DILUTED -> DILUTED_SHAPE;
			case CREATIVE -> CREATIVE_SHAPE;
			case DEFAULT, FABULOUS -> NORMAL_SHAPE;
		};
	}

	@Override
	public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		if (context instanceof EntityCollisionContext econtext
				&& econtext.getEntity() instanceof ManaBurstEntity) {

			return switch (this.variant) {
				case DILUTED -> DILUTED_SHAPE_INTERACT;
				case CREATIVE -> CREATIVE_SHAPE_INTERACT;
				case DEFAULT, FABULOUS -> NORMAL_SHAPE_INTERACT;
			};
		} else {
			return super.getCollisionShape(state, world, pos, context);
		}
	}

	@NotNull
	@Override
	public VoxelShape getInteractionShape(BlockState state, BlockGetter level, BlockPos pos) {
		return switch (this.variant) {
			case DILUTED -> DILUTED_SHAPE_INTERACT;
			case CREATIVE -> CREATIVE_SHAPE_INTERACT;
			case DEFAULT, FABULOUS -> NORMAL_SHAPE_INTERACT;
		};
	}

	@NotNull
	@Override
	public InteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		BlockEntity be = world.getBlockEntity(pos);
		Optional<DyeColor> itemColor = Optional.empty();
		if (stack.getItem() instanceof MysticalPetalItem petalItem) {
			itemColor = Optional.of(petalItem.color);
		}
		if (Block.byItem(stack.getItem()) instanceof BotaniaMushroomBlock mushroomBlock) {
			itemColor = Optional.of(mushroomBlock.color);
		}
		if (itemColor.isPresent() && be instanceof ManaPoolBlockEntity pool) {
			if (!itemColor.equals(pool.getColor())) {
				pool.setColor(itemColor);
				if (!player.getAbilities().instabuild) {
					stack.shrink(1);
				}
				return InteractionResult.SUCCESS;
			}
		}
		if (stack.is(Items.CLAY_BALL) && be instanceof ManaPoolBlockEntity pool && pool.getColor().isPresent()) {
			pool.setColor(Optional.empty());
			if (!player.getAbilities().instabuild) {
				stack.shrink(1);
			}
			return InteractionResult.SUCCESS;
		}
		return super.useItemOn(stack, state, world, pos, player, hand, hit);
	}

	@NotNull
	@Override
	public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
		return new ManaPoolBlockEntity(pos, state);
	}

	@Nullable
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		return createTickerHelper(type, BotaniaBlockEntities.POOL, level.isClientSide() ? ManaPoolBlockEntity::clientTick : ManaPoolBlockEntity::serverTick);
	}

	@Override
	public void entityInside(BlockState state, Level world, BlockPos pos, Entity entity, InsideBlockEffectApplier effectApplier, boolean isPrecise) {
		if (entity instanceof ItemEntity item && world.getBlockEntity(pos) instanceof ManaPoolBlockEntity pool) {
			pool.collideEntityItem(item);
		}
	}

	@NotNull
	@Override
	public RenderShape getRenderShape(BlockState state) {
		if (variant == Variant.FABULOUS) {
			return RenderShape.INVISIBLE;
		} else {
			return RenderShape.MODEL;
		}
	}

	@Override
	public boolean hasAnalogOutputSignal(BlockState state) {
		return true;
	}

	@Override
	public int getAnalogOutputSignal(BlockState state, Level world, BlockPos pos, Direction direction) {
		return world.getBlockEntity(pos) instanceof ManaPoolBlockEntity pool
				? ManaPoolBlockEntity.calculateComparatorLevel(pool.getCurrentMana(), pool.getMaxMana())
				: 0;
	}
}

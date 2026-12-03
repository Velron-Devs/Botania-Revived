package velrondevs.botania.common.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import org.jetbrains.annotations.NotNull;

import velrondevs.botania.client.gui.bag.PetalPouchContainer;
import velrondevs.botania.common.block.decor.BotaniaMushroomBlock;
import velrondevs.botania.common.helper.EntityHelper;
import velrondevs.botania.common.helper.InventoryHelper;
import velrondevs.botania.common.helper.ItemNBTHelper;
import velrondevs.botania.common.item.material.MysticalPetalItem;
import velrondevs.botania.common.lib.BotaniaTags;
import velrondevs.botania.registry.BotaniaBlocks;
import velrondevs.botania.registry.BotaniaItems;
import velrondevs.botania.registry.BotaniaSounds;
import velrondevs.botania.xplat.XplatAbstractions;

import java.util.List;
import java.util.function.Consumer;
import java.util.stream.IntStream;

public class PetalPouchItem extends Item {
	public static final int DYE_COUNT = 16;
	public static final int SIZE = 2 * DYE_COUNT;
	private static final String TAG_ACTIVE = "active";

	public PetalPouchItem(Properties props) {
		super(props);
	}

	public static Item getItemForSlot(int slot) {
		if (slot < DYE_COUNT) {
			return BotaniaItems.getPetal(DyeColor.byId(slot));
		}
		return BotaniaBlocks.getMushroom(DyeColor.byId(slot - DYE_COUNT)).asItem();
	}

	public static int getSlotFor(ItemStack stack) {
		if (stack.getItem() instanceof MysticalPetalItem petal) {
			return petal.color.getId();
		}
		if (Block.byItem(stack.getItem()) instanceof BotaniaMushroomBlock mushroom) {
			return DYE_COUNT + mushroom.color.getId();
		}
		return -1;
	}

	public static boolean isActive(ItemStack pouch) {
		return ItemNBTHelper.getBoolean(pouch, TAG_ACTIVE, true);
	}

	public static SimpleContainer getInventory(ItemStack stack) {
		return new ItemBackedInventory(stack, SIZE) {
			@Override
			public boolean canPlaceItem(int slot, @NotNull ItemStack stack) {
				return stack.is(getItemForSlot(slot));
			}
		};
	}

	private static boolean isConvertible(ItemStack stack) {
		return stack.is(BotaniaTags.Items.MYSTICAL_FLOWERS) || stack.is(BotaniaTags.Items.DOUBLE_MYSTICAL_FLOWERS);
	}

	private static ItemStack convert(Level level, ItemStack stack) {
		if (!(level instanceof ServerLevel serverLevel)) {
			return ItemStack.EMPTY;
		}
		CraftingInput input = CraftingInput.of(1, 1, List.of(stack.copyWithCount(1)));
		return serverLevel.recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, serverLevel)
				.map(holder -> holder.value().assemble(input))
				.filter(result -> !result.isEmpty() && getSlotFor(result) >= 0)
				.orElse(ItemStack.EMPTY);
	}

	private static int tryInsert(SimpleContainer inv, int slot, ItemStack source, ItemStack unit) {
		int perInput = unit.getCount();
		ItemStack existing = inv.getItem(slot);
		int maxStack = Math.min(unit.getMaxStackSize(), inv.getMaxStackSize());
		if (existing.isEmpty()) {
			int consumed = Math.min(source.getCount(), maxStack / perInput);
			if (consumed > 0) {
				inv.setItem(slot, unit.copyWithCount(consumed * perInput));
			}
			return consumed;
		}
		if (ItemStack.isSameItemSameComponents(existing, unit)) {
			int consumed = Math.min(source.getCount(), (maxStack - existing.getCount()) / perInput);
			if (consumed > 0) {
				existing.grow(consumed * perInput);
				inv.setChanged();
			}
			return consumed;
		}
		return 0;
	}

	public static boolean onPickupItem(ItemEntity entity, Player player) {
		ItemStack entityStack = entity.getItem();
		if (entityStack.isEmpty()) {
			return false;
		}
		int direct = getSlotFor(entityStack);
		boolean convertible = direct < 0 && isConvertible(entityStack);
		if (direct < 0 && !convertible) {
			return false;
		}

		Level level = player.level();
		boolean pickedUp = false;
		for (int i = 0; i < player.getInventory().getContainerSize() && !entityStack.isEmpty(); i++) {
			if (i == player.getInventory().getSelectedSlot()) {
				continue;
			}
			ItemStack pouch = player.getInventory().getItem(i);
			if (pouch.isEmpty() || !pouch.is(BotaniaItems.petalPouch)) {
				continue;
			}

			ItemStack unit;
			int slot;
			if (direct >= 0) {
				unit = entityStack.copyWithCount(1);
				slot = direct;
			} else {
				if (!isActive(pouch)) {
					continue;
				}
				unit = convert(level, entityStack);
				if (unit.isEmpty()) {
					continue;
				}
				slot = getSlotFor(unit);
			}

			SimpleContainer inv = getInventory(pouch);
			int consumed = tryInsert(inv, slot, entityStack, unit);
			if (consumed > 0) {
				entityStack.shrink(consumed);
				EntityHelper.syncItem(entity);
				inv.setChanged();
				player.take(entity, consumed);
				pickedUp = true;
			}
		}
		return pickedUp && entityStack.isEmpty();
	}

	@NotNull
	@Override
	public InteractionResult use(Level world, Player player, @NotNull InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (player.isSecondaryUseActive()) {
			toggleActive(world, player, stack);
			return InteractionResult.SUCCESS;
		}
		if (!world.isClientSide()) {
			XplatAbstractions.INSTANCE.openMenu((ServerPlayer) player, new MenuProvider() {
				@Override
				public Component getDisplayName() {
					return stack.getHoverName();
				}

				@Override
				public AbstractContainerMenu createMenu(int syncId, Inventory inv, Player player) {
					return new PetalPouchContainer(syncId, inv, stack);
				}
			}, buf -> buf.writeBoolean(hand == InteractionHand.MAIN_HAND));
		}
		return InteractionResult.SUCCESS;
	}

	private static void toggleActive(Level level, Player player, ItemStack stack) {
		ItemNBTHelper.setBoolean(stack, TAG_ACTIVE, !isActive(stack));
		level.playSound(player, player.getX(), player.getY(), player.getZ(), BotaniaSounds.petalPouchConfigure, SoundSource.NEUTRAL, 1F, 1F);
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> tooltip, TooltipFlag flag) {
		tooltip.accept(Component.translatable(isActive(stack) ? "botaniamisc.active" : "botaniamisc.inactive"));
	}

	@NotNull
	@Override
	public InteractionResult useOn(UseOnContext ctx) {
		Level world = ctx.getLevel();
		BlockPos pos = ctx.getClickedPos();
		Direction side = ctx.getClickedFace();

		if ((ctx.getPlayer() == null || ctx.getPlayer().isSecondaryUseActive())
				&& XplatAbstractions.INSTANCE.hasInventory(world, pos, side)) {
			if (!world.isClientSide()) {
				Container pouchInv = getInventory(ctx.getItemInHand());
				for (int i = 0; i < pouchInv.getContainerSize(); i++) {
					ItemStack contents = pouchInv.getItem(i);
					ItemStack rem = XplatAbstractions.INSTANCE.insertToInventory(world, pos, side, contents, false);
					pouchInv.setItem(i, rem);
				}
			}
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

	@Override
	public void onDestroyed(@NotNull ItemEntity entity) {
		var container = getInventory(entity.getItem());
		var stream = IntStream.range(0, container.getContainerSize())
				.mapToObj(container::getItem)
				.filter(s -> !s.isEmpty());
		ItemUtils.onContainerDestroyed(entity, stream);
		container.clearContent();
	}

	@Override
	public boolean overrideStackedOnOther(
			@NotNull ItemStack pouch, @NotNull Slot slot,
			@NotNull ClickAction clickAction, @NotNull Player player) {
		return InventoryHelper.overrideStackedOnOther(
				PetalPouchItem::getInventory,
				player.containerMenu instanceof PetalPouchContainer,
				pouch, slot, clickAction, player);
	}

	@Override
	public boolean overrideOtherStackedOnMe(
			@NotNull ItemStack pouch, @NotNull ItemStack toInsert,
			@NotNull Slot slot, @NotNull ClickAction clickAction,
			@NotNull Player player, @NotNull SlotAccess cursorAccess) {
		if (clickAction == ClickAction.SECONDARY && cursorAccess.get().isEmpty()) {
			toggleActive(player.level(), player, pouch);
			slot.set(pouch);
			return true;
		}
		return InventoryHelper.overrideOtherStackedOnMe(
				PetalPouchItem::getInventory,
				player.containerMenu instanceof PetalPouchContainer,
				pouch, toInsert, clickAction, cursorAccess);
	}
}

package velrondevs.botania.common.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.NotNull;

import velrondevs.botania.client.gui.bag.RunePouchContainer;
import velrondevs.botania.common.block.block_entity.RuneBoxBlockEntity;
import velrondevs.botania.common.helper.EntityHelper;
import velrondevs.botania.common.helper.InventoryHelper;
import velrondevs.botania.registry.BotaniaItems;
import velrondevs.botania.xplat.XplatAbstractions;

import java.util.stream.IntStream;

public class RunePouchItem extends Item {
	public RunePouchItem(Properties props) {
		super(props);
	}

	public static SimpleContainer getInventory(ItemStack stack) {
		return new ItemBackedInventory(stack, RuneBoxBlockEntity.SIZE) {
			@Override
			public boolean canPlaceItem(int slot, @NotNull ItemStack stack) {
				return stack.is(RuneBoxBlockEntity.getItemForSlot(slot));
			}
		};
	}

	public static boolean onPickupItem(ItemEntity entity, Player player) {
		ItemStack entityStack = entity.getItem();
		if (entityStack.isEmpty()) {
			return false;
		}
		int slot = RuneBoxBlockEntity.getSlotFor(entityStack);
		if (slot < 0) {
			return false;
		}

		boolean pickedUp = false;
		for (int i = 0; i < player.getInventory().getContainerSize() && !entityStack.isEmpty(); i++) {
			if (i == player.getInventory().selected) {
				continue;
			}
			ItemStack pouch = player.getInventory().getItem(i);
			if (pouch.isEmpty() || !pouch.is(BotaniaItems.runePouch)) {
				continue;
			}

			SimpleContainer inv = getInventory(pouch);
			ItemStack existing = inv.getItem(slot);
			if (!existing.isEmpty() && !ItemStack.isSameItemSameComponents(existing, entityStack)) {
				continue;
			}
			int maxStack = Math.min(entityStack.getMaxStackSize(), inv.getMaxStackSize());
			int consumed = Math.min(entityStack.getCount(), maxStack - existing.getCount());
			if (consumed > 0) {
				inv.setItem(slot, entityStack.copyWithCount(existing.getCount() + consumed));
				entityStack.shrink(consumed);
				EntityHelper.syncItem(entity);
				player.take(entity, consumed);
				pickedUp = true;
			}
		}
		return pickedUp && entityStack.isEmpty();
	}

	@NotNull
	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player player, @NotNull InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!world.isClientSide) {
			XplatAbstractions.INSTANCE.openMenu((ServerPlayer) player, new MenuProvider() {
				@Override
				public Component getDisplayName() {
					return stack.getHoverName();
				}

				@Override
				public AbstractContainerMenu createMenu(int syncId, Inventory inv, Player player) {
					return new RunePouchContainer(syncId, inv, stack);
				}
			}, buf -> buf.writeBoolean(hand == InteractionHand.MAIN_HAND));
		}
		return InteractionResultHolder.sidedSuccess(stack, world.isClientSide());
	}

	@NotNull
	@Override
	public InteractionResult useOn(UseOnContext ctx) {
		Level world = ctx.getLevel();
		BlockPos pos = ctx.getClickedPos();
		Direction side = ctx.getClickedFace();

		if ((ctx.getPlayer() == null || ctx.getPlayer().isSecondaryUseActive())
				&& XplatAbstractions.INSTANCE.hasInventory(world, pos, side)) {
			if (!world.isClientSide) {
				Container pouchInv = getInventory(ctx.getItemInHand());
				for (int i = 0; i < pouchInv.getContainerSize(); i++) {
					ItemStack contents = pouchInv.getItem(i);
					ItemStack rem = XplatAbstractions.INSTANCE.insertToInventory(world, pos, side, contents, false);
					pouchInv.setItem(i, rem);
				}
			}
			return InteractionResult.sidedSuccess(world.isClientSide());
		}
		return InteractionResult.PASS;
	}

	@Override
	public void onDestroyed(@NotNull ItemEntity entity) {
		var container = getInventory(entity.getItem());
		var stream = IntStream.range(0, container.getContainerSize())
				.mapToObj(container::getItem)
				.filter(s -> !s.isEmpty());
		ItemUtils.onContainerDestroyed(entity, stream.toList());
		container.clearContent();
	}

	@Override
	public boolean overrideStackedOnOther(
			@NotNull ItemStack pouch, @NotNull Slot slot,
			@NotNull ClickAction clickAction, @NotNull Player player) {
		return InventoryHelper.overrideStackedOnOther(
				RunePouchItem::getInventory,
				player.containerMenu instanceof RunePouchContainer,
				pouch, slot, clickAction, player);
	}

	@Override
	public boolean overrideOtherStackedOnMe(
			@NotNull ItemStack pouch, @NotNull ItemStack toInsert,
			@NotNull Slot slot, @NotNull ClickAction clickAction,
			@NotNull Player player, @NotNull SlotAccess cursorAccess) {
		return InventoryHelper.overrideOtherStackedOnMe(
				RunePouchItem::getInventory,
				player.containerMenu instanceof RunePouchContainer,
				pouch, toInsert, clickAction, cursorAccess);
	}
}

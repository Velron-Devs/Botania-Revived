package velrondevs.botania.common.entity;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gameevent.GameEvent;

import velrondevs.botania.registry.BotaniaAttachments;
import velrondevs.botania.registry.BotaniaItems;

/**
 * Phantom ink support for entities that do not support it natively (currently item frames: the frame is hidden while
 * it contains an item, and visible again while it is empty).
 */
public final class PhantomInked {

	public static boolean isInked(ItemFrame frame) {
		return frame.hasData(BotaniaAttachments.PHANTOM_INKED);
	}

	/**
	 * Called when the item in an item frame changes. If the frame has been phantom-inked, update its invisibility so
	 * it is still visible while empty.
	 */
	public static void updateItemFrame(ItemFrame frame, ItemStack stack) {
		if (!isInked(frame)) {
			return;
		}

		if (frame.isInvisible()) {
			if (stack.isEmpty()) {
				frame.setInvisible(false);
			}
		} else if (!stack.isEmpty()) {
			frame.setInvisible(true);
		}
	}

	/**
	 * Called when a player interacts with an item frame. If the player sneak-interacts while holding phantom ink, it
	 * is applied to the item frame, rather than putting it into the frame or rotating the framed item.
	 *
	 * @return true if the interaction was handled
	 */
	public static boolean applyToItemFrame(ItemFrame frame, Player player, InteractionHand hand) {
		if (!player.isSecondaryUseActive()) {
			return false;
		}
		ItemStack stack = player.getItemInHand(hand);
		if (stack.isEmpty() || !stack.is(BotaniaItems.phantomInk)) {
			return false;
		}

		if (!isInked(frame) && !frame.level().isClientSide()) {
			frame.setData(BotaniaAttachments.PHANTOM_INKED, true);
			frame.gameEvent(GameEvent.BLOCK_CHANGE, player);
			stack.consume(1, player);
			updateItemFrame(frame, frame.getItem());
		}
		return true;
	}

	private PhantomInked() {}
}

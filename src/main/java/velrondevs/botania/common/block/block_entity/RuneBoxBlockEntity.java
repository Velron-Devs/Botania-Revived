package velrondevs.botania.common.block.block_entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import velrondevs.botania.common.block.ItemBoxKind;
import velrondevs.botania.registry.BotaniaBlockEntities;
import velrondevs.botania.registry.BotaniaItems;

import java.util.List;

public class RuneBoxBlockEntity extends ItemBoxBlockEntity {
	public static final int SIZE = 20;

	public RuneBoxBlockEntity(BlockPos pos, BlockState state) {
		super(BotaniaBlockEntities.RUNE_BOX, pos, state);
	}

	// One slot per rune, in the order shown in the GUI
	public static Item getItemForSlot(int slot) {
		return Runes.ALL.get(slot);
	}

	public static int getSlotFor(ItemStack stack) {
		return Runes.ALL.indexOf(stack.getItem());
	}

	public static SimpleContainer createContainer() {
		return ItemBoxKind.RUNE.createContainer();
	}

	@Override
	protected SimpleContainer createItemHandler() {
		return createItemHandler(ItemBoxKind.RUNE);
	}

	private static class Runes {
		private static final List<Item> ALL = List.of(
				BotaniaItems.runeWater, BotaniaItems.runeFire, BotaniaItems.runeEarth, BotaniaItems.runeAir,
				BotaniaItems.runeSpring, BotaniaItems.runeSummer, BotaniaItems.runeAutumn, BotaniaItems.runeWinter,
				BotaniaItems.runeMana, BotaniaItems.runeLust, BotaniaItems.runeGluttony, BotaniaItems.runeGreed,
				BotaniaItems.runeSloth, BotaniaItems.runeWrath, BotaniaItems.runeEnvy, BotaniaItems.runePride,
				BotaniaItems.runeDeception, BotaniaItems.runeLight, BotaniaItems.runeShadow, BotaniaItems.runeStorm);
	}
}

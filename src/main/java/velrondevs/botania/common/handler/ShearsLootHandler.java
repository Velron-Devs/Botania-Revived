package velrondevs.botania.common.handler;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

import velrondevs.botania.common.item.equipment.tool.manasteel.ManasteelShearsItem;
import velrondevs.botania.common.lib.BotaniaTags;

import java.util.List;

public final class ShearsLootHandler {
	private ShearsLootHandler() {}

	public static void onBlockDrops(BlockDropsEvent event) {
		ItemStack tool = event.getTool();
		BlockState state = event.getState();
		if (!(tool.getItem() instanceof ManasteelShearsItem) || !(event.getLevel() instanceof ServerLevel level)
				|| !state.is(BotaniaTags.Blocks.SHEARS_VANILLA_DROPS)) {
			return;
		}
		ItemStack vanillaShears = new ItemStack(Items.SHEARS);
		vanillaShears.set(DataComponents.ENCHANTMENTS, tool.getEnchantments());
		BlockPos pos = event.getPos();
		LootParams.Builder params = new LootParams.Builder(level)
				.withParameter(LootContextParams.ORIGIN, pos.getCenter())
				.withParameter(LootContextParams.BLOCK_STATE, state)
				.withParameter(LootContextParams.TOOL, vanillaShears)
				.withOptionalParameter(LootContextParams.THIS_ENTITY, event.getBreaker())
				.withOptionalParameter(LootContextParams.BLOCK_ENTITY, event.getBlockEntity());
		List<ItemStack> drops = state.getDrops(params);
		event.getDrops().clear();
		for (ItemStack drop : drops) {
			event.getDrops().add(new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, drop));
		}
	}
}

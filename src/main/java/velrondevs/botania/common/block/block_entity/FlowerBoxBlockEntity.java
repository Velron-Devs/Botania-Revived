package velrondevs.botania.common.block.block_entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.level.block.state.BlockState;

import velrondevs.botania.common.block.ItemBoxKind;
import velrondevs.botania.registry.BotaniaBlockEntities;

public class FlowerBoxBlockEntity extends ItemBoxBlockEntity {
	public FlowerBoxBlockEntity(BlockPos pos, BlockState state) {
		super(BotaniaBlockEntities.FLOWER_BOX, pos, state);
	}

	@Override
	protected SimpleContainer createItemHandler() {
		return createItemHandler(ItemBoxKind.FLOWER);
	}
}

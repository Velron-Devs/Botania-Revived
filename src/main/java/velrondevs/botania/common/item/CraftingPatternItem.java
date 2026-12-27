package velrondevs.botania.common.item;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.CrafterBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

import org.jetbrains.annotations.NotNull;

import velrondevs.botania.api.state.BotaniaStateProperties;
import velrondevs.botania.api.state.enums.CraftyCratePattern;
import velrondevs.botania.common.block.block_entity.CraftyCrateBlockEntity;
import velrondevs.botania.registry.BotaniaBlockEntities;
import velrondevs.botania.registry.BotaniaBlocks;

public class CraftingPatternItem extends Item {
	public final CraftyCratePattern pattern;

	public CraftingPatternItem(CraftyCratePattern pattern, Properties props) {
		super(props);
		this.pattern = pattern;
	}

	@NotNull
	@Override
	public InteractionResult useOn(UseOnContext ctx) {
		Level world = ctx.getLevel();
		BlockPos pos = ctx.getClickedPos();
		BlockState state = world.getBlockState(pos);

		if (state.is(BotaniaBlocks.craftCrate)) {
			if (pattern != state.getValue(BotaniaStateProperties.CRATE_PATTERN)) {
				world.setBlockAndUpdate(pos, state.setValue(BotaniaStateProperties.CRATE_PATTERN, this.pattern));
				if (!world.isClientSide) {
					world.getBlockEntity(pos, BotaniaBlockEntities.CRAFT_CRATE)
							.ifPresent(CraftyCrateBlockEntity::ejectLocked);
				}
				return InteractionResult.sidedSuccess(world.isClientSide());
			}
		} else if (world.getBlockEntity(pos) instanceof CrafterBlockEntity crafter) {
			if (!world.isClientSide) {
				float clickPitch;
				if (canApplyConfiguration(pattern, crafter)) {
					if (isConfigurationDifferent(pattern, crafter)) {
						for (int slot = 0; slot < CrafterBlockEntity.CONTAINER_SIZE; slot++) {
							crafter.setSlotState(slot, pattern.openSlots.get(slot));
						}
						clickPitch = 0.75f;
					} else {
						clickPitch = 1f;
					}
				} else {
					clickPitch = 1.2f;
				}
				world.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.5f, clickPitch);
				world.gameEvent(ctx.getPlayer(), GameEvent.BLOCK_ACTIVATE, pos);
			}
			return InteractionResult.sidedSuccess(world.isClientSide());
		}

		return InteractionResult.PASS;
	}

	/** A pattern can only lock slots of a crafter that are currently empty. */
	private static boolean canApplyConfiguration(CraftyCratePattern pattern, CrafterBlockEntity crafter) {
		if (pattern.openSlots.size() != CrafterBlockEntity.CONTAINER_SIZE) {
			return false;
		}
		for (int slot = 0; slot < CrafterBlockEntity.CONTAINER_SIZE; slot++) {
			if (!pattern.openSlots.get(slot) && !crafter.getItem(slot).isEmpty()) {
				return false;
			}
		}
		return true;
	}

	private static boolean isConfigurationDifferent(CraftyCratePattern pattern, CrafterBlockEntity crafter) {
		for (int slot = 0; slot < CrafterBlockEntity.CONTAINER_SIZE; slot++) {
			if (pattern.openSlots.get(slot) == crafter.isSlotDisabled(slot)) {
				return true;
			}
		}
		return false;
	}
}

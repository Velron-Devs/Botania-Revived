package velrondevs.botania.mixin;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.EatBlockGoal;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

import velrondevs.botania.common.block.BotaniaGrassBlock;

/**
 * Allows sheep (and other mobs using the eat block goal) to eat Botania's grass variants, and applies the effects of
 * the variants that have some.
 */
@Mixin(EatBlockGoal.class)
public class EatBlockGoalMixin {

	@Unique
	private BlockState botania_eatenState;

	@WrapOperation(
		method = "canUse",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z",
			ordinal = 0
		),
		slice = @Slice(
			from = @At(
				value = "FIELD",
				target = "Lnet/minecraft/world/level/block/Blocks;GRASS_BLOCK:Lnet/minecraft/world/level/block/Block;",
				opcode = Opcodes.GETSTATIC
			)
		)
	)
	private boolean botania_canUseOnBotaniaGrass(BlockState instance, Block block, Operation<Boolean> original) {
		return original.call(instance, block) || instance.getBlock() instanceof BotaniaGrassBlock;
	}

	@WrapOperation(
		method = "tick",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z",
			ordinal = 0
		),
		slice = @Slice(
			from = @At(
				value = "FIELD",
				target = "Lnet/minecraft/world/level/block/Blocks;GRASS_BLOCK:Lnet/minecraft/world/level/block/Block;",
				opcode = Opcodes.GETSTATIC
			)
		)
	)
	private boolean botania_eatBotaniaGrass(BlockState instance, Block block, Operation<Boolean> original) {
		boolean eats = original.call(instance, block) || instance.getBlock() instanceof BotaniaGrassBlock;
		botania_eatenState = eats ? instance : null;
		return eats;
	}

	/**
	 * After eating a Botania grass variant, apply its eating effect(s).
	 */
	@WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;ate()V"))
	private void botania_applyEatingEffects(Mob eater, Operation<Void> original) {
		BlockState eaten = botania_eatenState;
		botania_eatenState = null;
		original.call(eater);
		if (eaten != null && eaten.getBlock() instanceof BotaniaGrassBlock grass) {
			grass.onEatenBy(eater);
		}
	}
}

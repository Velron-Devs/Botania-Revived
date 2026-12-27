package velrondevs.botania.mixin;

import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;

import com.llamalad7.mixinextras.sugar.Local;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Slice;

import velrondevs.botania.common.block.PetalApothecaryBlock;

import java.util.function.Predicate;

/**
 * Lets pointed dripstone stalactites fill Petal Apothecaries just like they fill cauldrons.
 */
@Mixin(PointedDripstoneBlock.class)
public class PointedDripstoneBlockMixin {
	@ModifyVariable(
		method = "findFillableCauldronBelowStalactiteTip", ordinal = 0, at = @At(value = "LOAD", ordinal = 0),
		slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/core/Direction;getAxisDirection()Lnet/minecraft/core/Direction$AxisDirection;"))
	)
	private static Predicate<BlockState> botania_isCauldronOrApothecary(Predicate<BlockState> cauldronPredicate, @Local(argsOnly = true) Fluid fluid) {
		return cauldronPredicate.or(blockState -> blockState.getBlock() instanceof PetalApothecaryBlock apothecary
				&& apothecary.canReceiveStalactiteDrip(blockState, fluid));
	}
}

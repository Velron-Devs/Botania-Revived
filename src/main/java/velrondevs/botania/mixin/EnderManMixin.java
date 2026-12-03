package velrondevs.botania.mixin;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import velrondevs.botania.common.block.flower.functional.VinculotusBlockEntity;

@Mixin(EnderMan.class)
public abstract class EnderManMixin extends Monster {

	protected EnderManMixin(EntityType<? extends Monster> entityType, Level level) {
		super(entityType, level);
	}

	@Inject(method = "teleport(DDD)Z", at = @At("HEAD"), cancellable = true)
	private void botania$preventTeleportation(double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
		if (!level().isClientSide && VinculotusBlockEntity.preventEndermanTeleport(this)) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "teleport(DDD)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/EnderMan;isSilent()Z"))
	private void botania$disableFutureTeleportation(double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
		if (!level().isClientSide) {
			VinculotusBlockEntity.postEndermanTeleport(this);
		}
	}
}

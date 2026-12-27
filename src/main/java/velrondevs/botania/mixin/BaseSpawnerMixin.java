package velrondevs.botania.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import velrondevs.botania.common.block.block_entity.LifeImbuerBlockEntity;

@Mixin(BaseSpawner.class)
public class BaseSpawnerMixin {

	@WrapOperation(
		method = "clientTick",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/level/BaseSpawner;isNearPlayer(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)Z"
		)
	)
	private boolean botania_isNearPlayerClient(BaseSpawner instance, Level level, BlockPos pos, Operation<Boolean> original) {
		boolean nearPlayer = original.call(instance, level, pos);
		if (!nearPlayer && level.getBlockEntity(pos.above()) instanceof LifeImbuerBlockEntity imbuer) {
			return imbuer.clientTickActive();
		}
		return nearPlayer;
	}

	@WrapOperation(
		method = "serverTick",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/level/BaseSpawner;isNearPlayer(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)Z"
		)
	)
	private boolean botania_isNearPlayerServer(BaseSpawner instance, Level level, BlockPos pos, Operation<Boolean> original,
			@Share("botania_imbuerWithMana") LocalRef<Boolean> imbuerWithMana) {
		boolean nearPlayer = original.call(instance, level, pos);
		boolean withMana = level.getBlockState(pos).is(Blocks.SPAWNER)
				&& level.getBlockEntity(pos.above()) instanceof LifeImbuerBlockEntity imbuer
				&& imbuer.tryConsumeMana(nearPlayer);
		imbuerWithMana.set(withMana);
		return nearPlayer || withMana;
	}

	/**
	 * Mobs spawned while the imbuer keeps the spawner running should not be removed instantly when no player is around.
	 */
	@Inject(
		method = "serverTick",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/level/SpawnData;getEquipment()Ljava/util/Optional;"
		)
	)
	private void botania_applySlowDespawn(ServerLevel serverLevel, BlockPos pos, CallbackInfo ci, @Local Mob mob,
			@Share("botania_imbuerWithMana") LocalRef<Boolean> imbuerWithMana) {
		if (Boolean.TRUE.equals(imbuerWithMana.get())) {
			LifeImbuerBlockEntity.applySlowDespawn(serverLevel, pos, mob);
		}
	}

	/**
	 * Do not spawn mobs in chunks that are not entity ticking (they would sit there frozen).
	 */
	@WrapOperation(
		method = "serverTick",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;noCollision(Lnet/minecraft/world/phys/AABB;)Z")
	)
	private boolean botania_shouldSpawnMob(ServerLevel serverLevel, AABB aabb, Operation<Boolean> original) {
		return serverLevel.isPositionEntityTicking(BlockPos.containing(aabb.getBottomCenter()))
				&& original.call(serverLevel, aabb);
	}
}

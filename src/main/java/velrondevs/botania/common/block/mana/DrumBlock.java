package velrondevs.botania.common.block.mana;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Shearable;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.cow.MushroomCow;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.armadillo.Armadillo;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import org.jetbrains.annotations.NotNull;

import velrondevs.botania.api.internal.ManaBurst;
import velrondevs.botania.api.mana.ManaTrigger;
import velrondevs.botania.common.block.BotaniaWaterloggedBlock;
import velrondevs.botania.common.block.flower.functional.BergamuteBlockEntity;
import velrondevs.botania.common.helper.EntityHelper;
import velrondevs.botania.common.item.HornItem;
import velrondevs.botania.common.lib.BotaniaTags;
import velrondevs.botania.mixin.ArmadilloAccessor;
import velrondevs.botania.mixin.LivingEntityAccessor;
import velrondevs.botania.mixin.MushroomCowAccessor;
import velrondevs.botania.registry.BotaniaItems;
import velrondevs.botania.registry.BotaniaSounds;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DrumBlock extends BotaniaWaterloggedBlock {

	public static final int MAX_NUM_SHEARED = 4;
	public static final int GATHER_RANGE = 10;
	public static final int MINIMUM_REMAINING_EGG_TIME = 600;
	public static final int STARTLED_EGG_TIME = 200;
	public static final int MINIMUM_ARMADILLO_STARTLED_TIME = 50;

	public enum Variant {
		WILD,
		GATHERING,
		CANOPY
	}

	private static final VoxelShape SHAPE = Block.box(3, 1, 3, 13, 15, 13);
	private final Variant variant;

	public DrumBlock(Variant v, Properties builder) {
		super(builder);
		this.variant = v;
	}

	@NotNull
	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext ctx) {
		return SHAPE;
	}

	public static void gatherProduce(Level world, BlockPos pos) {
		List<Mob> mobs = world.getEntitiesOfClass(Mob.class, new AABB(Vec3.atLowerCornerOf(pos.offset(-GATHER_RANGE, -GATHER_RANGE, -GATHER_RANGE)), Vec3.atLowerCornerOf(pos.offset(GATHER_RANGE + 1, GATHER_RANGE + 1, GATHER_RANGE + 1))),
				mob -> mob.isAlive() && !BergamuteBlockEntity.isBergamuteNearby(world, mob.getX(), mob.getY(), mob.getZ()));
		List<Shearable> shearables = new ArrayList<>();

		for (Mob mob : mobs) {
			if (mob instanceof Chicken chicken && !chicken.isBaby() && !chicken.isChickenJockey()) {
				speedUpEggLaying(chicken);
			}
			if (mob instanceof Armadillo armadillo) {
				speedUpScuteDropping(armadillo);
			}
			if (mob.getType().builtInRegistryHolder().is(BotaniaTags.Entities.DRUM_MILKABLE) && !mob.isBaby()) {
				convertNearby(mob, Items.BUCKET, Items.MILK_BUCKET);
			}
			if (mob instanceof MushroomCow mooshroom && !mooshroom.isBaby()) {
				if (mooshroom.getVariant() == MushroomCow.Variant.BROWN && ((MushroomCowAccessor) mooshroom).getStewEffects() != null) {
					fillBowlSuspiciously(mooshroom);
				}
				convertNearby(mob, Items.BOWL, Items.MUSHROOM_STEW);
			}
			if (mob instanceof Shearable shearable && !mob.getType().builtInRegistryHolder().is(BotaniaTags.Entities.DRUM_NO_SHEARING) && shearable.readyForShearing()) {
				shearables.add(shearable);
			}
		}

		Collections.shuffle(shearables);
		int sheared = 0;

		for (Shearable shearable : shearables) {
			if (sheared > MAX_NUM_SHEARED) {
				break;
			}

			shearable.shear((ServerLevel) ((Entity) shearable).level(), SoundSource.BLOCKS, new ItemStack(Items.SHEARS));
			++sheared;
		}
	}

	private static void speedUpEggLaying(Chicken chicken) {
		if (chicken.eggTime > MINIMUM_REMAINING_EGG_TIME) {
			chicken.eggTime = Math.max(MINIMUM_REMAINING_EGG_TIME, chicken.eggTime / 2);
		} else if (chicken.eggTime < STARTLED_EGG_TIME && chicken.eggTime > 1) {
			chicken.eggTime = 1;
			((LivingEntityAccessor) chicken).botania_playHurtSound(chicken.damageSources().magic());
		}
	}

	private static void speedUpScuteDropping(Armadillo armadillo) {
		// some adult armadillos might eventually get used to it
		boolean startle = armadillo.isBaby() || armadillo.tickCount > 10
				&& (Math.abs(armadillo.getUUID().getMostSignificantBits()) % 11) / Math.log(armadillo.tickCount) < 1;
		if (!armadillo.isBaby()) {
			int scuteTime = Math.max(((ArmadilloAccessor) armadillo).botania_getScuteTime() / 2 - 20,
					armadillo.isScared() || !startle ? 0 : 5);
			((ArmadilloAccessor) armadillo).botania_setScuteTime(scuteTime);
		}
		if (startle && armadillo.getBrain().getTimeUntilExpiry(MemoryModuleType.DANGER_DETECTED_RECENTLY) < MINIMUM_ARMADILLO_STARTLED_TIME) {
			long startleTimeModifier = (int) Math.abs(armadillo.getUUID().getMostSignificantBits()) % 20;
			armadillo.getBrain().setMemoryWithExpiry(MemoryModuleType.DANGER_DETECTED_RECENTLY, true,
					MINIMUM_ARMADILLO_STARTLED_TIME + startleTimeModifier);
		}
	}

	private static void convertNearby(Mob mob, Item from, Item to) {
		Level world = mob.level();
		List<ItemEntity> fromEntities = world.getEntitiesOfClass(ItemEntity.class, mob.getBoundingBox(),
				itemEntity -> itemEntity.isAlive() && itemEntity.getItem().is(from));
		for (ItemEntity fromEntity : fromEntities) {
			ItemStack fromStack = fromEntity.getItem();
			for (int i = fromStack.getCount(); i > 0; i--) {
				spawnItem(mob, new ItemStack(to));
			}
			fromEntity.discard();
		}
	}

	private static void spawnItem(Mob mob, ItemStack to) {
		Level world = mob.level();
		ItemEntity ent = mob.spawnAtLocation((ServerLevel) world, to, 1.0F);
		if (ent == null) {
			return;
		}
		ent.setDeltaMovement(ent.getDeltaMovement().add(
				world.getRandom().nextFloat() * 0.05F,
				(world.getRandom().nextFloat() - world.getRandom().nextFloat()) * 0.1F,
				(world.getRandom().nextFloat() - world.getRandom().nextFloat()) * 0.1F
		));
	}

	private static void fillBowlSuspiciously(MushroomCow mushroomCow) {
		MushroomCowAccessor mushroomCowAccessor = (MushroomCowAccessor) mushroomCow;
		SuspiciousStewEffects effects = mushroomCowAccessor.getStewEffects();

		Level world = mushroomCow.level();
		List<ItemEntity> bowlItemEntities = world.getEntitiesOfClass(ItemEntity.class, mushroomCow.getBoundingBox(),
				itemEntity -> itemEntity.getItem().is(Items.BOWL) && !itemEntity.getItem().isEmpty());
		for (ItemEntity bowlItemEntity : bowlItemEntities) {
			ItemStack bowlItem = bowlItemEntity.getItem();
			ItemStack stewItem = new ItemStack(Items.SUSPICIOUS_STEW);
			stewItem.set(DataComponents.SUSPICIOUS_STEW_EFFECTS, effects);
			spawnItem(mushroomCow, stewItem);

			EntityHelper.shrinkItem(bowlItemEntity);
			if (bowlItem.getCount() == 0) {
				bowlItemEntity.discard();
			}

			mushroomCowAccessor.setStewEffects(null);
			break;
		}
	}

	public static class ManaTriggerImpl implements ManaTrigger {
		private final Level world;
		private final BlockPos pos;
		private final Variant variant;

		public ManaTriggerImpl(Level world, BlockPos pos, BlockState state) {
			this.world = world;
			this.pos = pos;
			this.variant = ((DrumBlock) state.getBlock()).variant;
		}

		@Override
		public void onBurstCollision(ManaBurst burst) {
			if (burst.isFake()) {
				return;
			}
			if (world.isClientSide()) {
				world.addParticle(ParticleTypes.NOTE, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5D, 1.0 / 24.0, 0, 0);
				return;
			} else if (burst.entity().getOwner() instanceof ServerPlayer player
					&& player.blockActionRestricted(world, pos, player.gameMode.getGameModeForPlayer())) {
				return;
			}
			switch (variant) {
				case WILD -> HornItem.breakGrass(world, new ItemStack(BotaniaItems.grassHorn), pos, null);
				case CANOPY -> HornItem.breakGrass(world, new ItemStack(BotaniaItems.leavesHorn), pos, null);
				case GATHERING -> gatherProduce(world, pos);
			}

			for (int i = 0; i < 10; i++) {
				world.playSound(null, pos, BotaniaSounds.drum, SoundSource.BLOCKS, 1F, 1F);
			}
		}
	}
}

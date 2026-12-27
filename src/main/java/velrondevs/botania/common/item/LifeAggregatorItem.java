package velrondevs.botania.common.item;

import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import java.util.function.Consumer;
import net.minecraft.world.item.component.TooltipDisplay;
import com.mojang.datafixers.util.Pair;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.entity.TrialSpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import velrondevs.botania.common.helper.ItemNBTHelper;
import velrondevs.botania.client.fx.SparkleParticleData;
import velrondevs.botania.client.fx.WispParticleData;
import velrondevs.botania.common.advancements.UseItemSuccessTrigger;
import velrondevs.botania.common.helper.PlayerHelper;

import java.util.List;

public class LifeAggregatorItem extends Item {

	private static final String TAG_SPAWNER = "spawner";
	private static final String TAG_SPAWN_DATA = "SpawnData";
	private static final String TAG_ID = "id";
	/** Key of the current spawn data in the saved data of a trial spawner */
	private static final String TAG_TRIAL_SPAWN_DATA = "spawn_data";
	/** Block id of the stored spawner; absent for regular spawners stored by older versions */
	private static final String TAG_BLOCK = "block";
	/** Entity id to display for stored trial spawners */
	private static final String TAG_MOB = "mob";
	/** Block state properties of the stored spawner */
	private static final String TAG_BLOCK_STATE = "block_state";

	public LifeAggregatorItem(Properties props) {
		super(props);
	}

	@Nullable
	private static Identifier getEntityId(ItemStack stack) {
		CompoundTag tag = ItemNBTHelper.getCompound(stack, TAG_SPAWNER, true);
		if (tag == null) {
			return null;
		}

		String mob = ItemNBTHelper.getString(stack, TAG_MOB, "");
		if (mob != null && !mob.isEmpty()) {
			return Identifier.tryParse(mob);
		}

		if (tag.contains(TAG_SPAWN_DATA)) {
			tag = tag.getCompoundOrEmpty(TAG_SPAWN_DATA);
			var spawnData = SpawnData.CODEC.parse(NbtOps.INSTANCE, tag);
			return spawnData.result()
					.filter(sd -> sd.getEntityToSpawn().contains(TAG_ID))
					.map(sd -> Identifier.tryParse(sd.getEntityToSpawn().getStringOr(TAG_ID, "")))
					.orElse(null);
		}

		return null;
	}

	private static boolean isTrialSpawnerStored(ItemStack stack) {
		return ItemNBTHelper.verifyExistance(stack, TAG_SPAWNER)
				&& Blocks.TRIAL_SPAWNER.equals(getStoredBlock(stack));
	}

	private static Block getStoredBlock(ItemStack stack) {
		String id = ItemNBTHelper.getString(stack, TAG_BLOCK, "");
		if (id != null && !id.isEmpty()) {
			Identifier loc = Identifier.tryParse(id);
			if (loc != null && BuiltInRegistries.BLOCK.getOptional(loc).filter(b -> b == Blocks.TRIAL_SPAWNER).isPresent()) {
				return Blocks.TRIAL_SPAWNER;
			}
		}
		return Blocks.SPAWNER;
	}

	public static boolean hasData(ItemStack stack) {
		return getEntityId(stack) != null || isTrialSpawnerStored(stack);
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext world, TooltipDisplay tooltipDisplay, Consumer<Component> infoList, TooltipFlag flags) {
		if (isTrialSpawnerStored(stack)) {
			infoList.accept(Blocks.TRIAL_SPAWNER.getName());
		}
		Identifier id = getEntityId(stack);
		if (id != null) {
			BuiltInRegistries.ENTITY_TYPE.getOptional(id).ifPresent(type -> infoList.accept(type.getDescription()));
		}
	}

	@NotNull
	@Override
	public InteractionResult useOn(UseOnContext ctx) {
		if (!hasData(ctx.getItemInHand())) {
			return captureSpawner(ctx)
					? InteractionResult.SUCCESS
					: InteractionResult.PASS;
		} else {
			return placeSpawner(ctx);
		}
	}

	private InteractionResult placeSpawner(UseOnContext ctx) {
		ItemStack useStack = new ItemStack(getStoredBlock(ctx.getItemInHand()));
		Pair<InteractionResult, BlockPos> res = PlayerHelper.substituteUseTrackPos(ctx, useStack);

		if (res.getFirst().consumesAction()) {
			Level world = ctx.getLevel();
			BlockPos pos = res.getSecond();
			ItemStack mover = ctx.getItemInHand();

			if (!world.isClientSide()) {
				CompoundTag storedSpawner = ItemNBTHelper.getCompound(mover, TAG_SPAWNER, false);
				CompoundTag storedState = ItemNBTHelper.getCompound(mover, TAG_BLOCK_STATE, false);
				if (ctx.getPlayer() != null) {
					ctx.getPlayer().onEquippedItemBroken(mover.getItem(), ctx.getHand().asEquipmentSlot());
				}
				mover.shrink(1);

				BlockState placedState = world.getBlockState(pos);
				BlockState restoredState = applyStoredState(placedState, storedState);
				if (restoredState != placedState) {
					world.setBlock(pos, restoredState, Block.UPDATE_ALL);
				}

				BlockEntity te = world.getBlockEntity(pos);
				if (te instanceof SpawnerBlockEntity || te instanceof TrialSpawnerBlockEntity) {
					CompoundTag spawnerTag = storedSpawner;
					spawnerTag.putInt("x", pos.getX());
					spawnerTag.putInt("y", pos.getY());
					spawnerTag.putInt("z", pos.getZ());
					te.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, world.registryAccess(), spawnerTag));
				}
			} else {
				for (int i = 0; i < 100; i++) {
					SparkleParticleData data = SparkleParticleData.sparkle(0.45F + 0.2F * (float) Math.random(), (float) Math.random(), (float) Math.random(), (float) Math.random(), 6);
					world.addParticle(data, pos.getX() + Math.random(), pos.getY() + Math.random(), pos.getZ() + Math.random(), 0, 0, 0);
				}
			}
		}

		return res.getFirst();
	}

	private boolean captureSpawner(UseOnContext ctx) {
		Level world = ctx.getLevel();
		BlockPos pos = ctx.getClickedPos();
		ItemStack stack = ctx.getItemInHand();
		Player player = ctx.getPlayer();
		BlockState state = world.getBlockState(pos);

		if (state.is(Blocks.SPAWNER) || state.is(Blocks.TRIAL_SPAWNER)) {
			if (!world.isClientSide()) {
				BlockEntity be = world.getBlockEntity(pos);
				if (be instanceof SpawnerBlockEntity || be instanceof TrialSpawnerBlockEntity) {
					CompoundTag saved = be.saveWithFullMetadata(world.registryAccess());
					ItemNBTHelper.set(stack, TAG_SPAWNER, saved);
					ItemNBTHelper.removeEntry(stack, TAG_BLOCK);
					ItemNBTHelper.removeEntry(stack, TAG_MOB);
					ItemNBTHelper.removeEntry(stack, TAG_BLOCK_STATE);
					if (be instanceof TrialSpawnerBlockEntity trial) {
						ItemNBTHelper.setString(stack, TAG_BLOCK, BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString());
						ItemNBTHelper.set(stack, TAG_BLOCK_STATE, gatherStateData(state));
						Identifier mob = findTrialSpawnerMob(trial, saved, world.getRandom());
						if (mob != null) {
							ItemNBTHelper.setString(stack, TAG_MOB, mob.toString());
						}
					}
					world.destroyBlock(pos, false);
					if (player != null) {
						player.getCooldowns().addCooldown(stack, 20);
						if (player instanceof ServerPlayer serverPlayer) {
							UseItemSuccessTrigger.INSTANCE.trigger(
									serverPlayer, stack, serverPlayer.level(),
									pos.getX(), pos.getY(), pos.getZ()
							);
						}
						player.onEquippedItemBroken(stack.getItem(), ctx.getHand().asEquipmentSlot());
					}
				}
			} else {
				for (int i = 0; i < 50; i++) {
					float red = (float) Math.random();
					float green = (float) Math.random();
					float blue = (float) Math.random();
					WispParticleData data = WispParticleData.wisp((float) Math.random() * 0.1F + 0.05F, red, green, blue);
					world.addParticle(data, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, (float) (Math.random() - 0.5F) * 0.15F, (float) (Math.random() - 0.5F) * 0.15F, (float) (Math.random() - 0.5F) * 0.15F);
				}
			}
			return true;
		} else {
			return false;
		}
	}

	/** Finds the entity a trial spawner is going to spawn, to display it in the tooltip. */
	@Nullable
	private static Identifier findTrialSpawnerMob(TrialSpawnerBlockEntity trial, CompoundTag saved, RandomSource random) {
		SpawnData spawnData = null;
		if (saved.contains(TAG_TRIAL_SPAWN_DATA)) {
			spawnData = SpawnData.CODEC.parse(NbtOps.INSTANCE, saved.get(TAG_TRIAL_SPAWN_DATA)).result().orElse(null);
		}
		if (spawnData == null || !spawnData.getEntityToSpawn().contains(TAG_ID)) {
			spawnData = trial.getTrialSpawner().activeConfig().spawnPotentialsDefinition().getRandom(random).orElse(null);
		}
		if (spawnData == null) {
			return null;
		}
		String id = spawnData.getEntityToSpawn().getStringOr(TAG_ID, "");
		return id.isEmpty() ? null : Identifier.tryParse(id);
	}

	private static CompoundTag gatherStateData(BlockState state) {
		CompoundTag tag = new CompoundTag();
		for (Property<?> property : state.getProperties()) {
			tag.putString(property.getName(), getValueName(state, property));
		}
		return tag;
	}

	private static <T extends Comparable<T>> String getValueName(BlockState state, Property<T> property) {
		return property.getName(state.getValue(property));
	}

	private static BlockState applyStoredState(BlockState state, CompoundTag tag) {
		for (Property<?> property : state.getProperties()) {
			if (tag.getString(property.getName()).isPresent()) {
				state = withValueName(state, property, tag.getStringOr(property.getName(), ""));
			}
		}
		return state;
	}

	private static <T extends Comparable<T>> BlockState withValueName(BlockState state, Property<T> property, String name) {
		return property.getValue(name).map(value -> state.setValue(property, value)).orElse(state);
	}
}

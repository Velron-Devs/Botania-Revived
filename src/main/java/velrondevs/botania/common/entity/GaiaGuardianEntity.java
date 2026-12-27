package velrondevs.botania.common.entity;

import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableList;

import net.minecraft.ChatFormatting;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.*;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import vazkii.patchouli.api.IMultiblock;
import vazkii.patchouli.api.PatchouliAPI;

import velrondevs.botania.api.internal.ManaBurst;
import velrondevs.botania.client.fx.WispParticleData;
import velrondevs.botania.common.advancements.GaiaGuardianNoArmorTrigger;
import velrondevs.botania.common.helper.MathHelper;
import velrondevs.botania.common.helper.PlayerHelper;
import velrondevs.botania.common.helper.VecHelper;
import velrondevs.botania.common.lib.BotaniaTags;
import velrondevs.botania.common.proxy.Proxy;
import velrondevs.botania.mixin.BeaconBlockEntityAccessor;
import velrondevs.botania.network.EffectType;
import velrondevs.botania.network.clientbound.BotaniaEffectPacket;
import velrondevs.botania.network.clientbound.SpawnGaiaGuardianPacket;
import velrondevs.botania.registry.BotaniaBlocks;
import velrondevs.botania.registry.BotaniaEntities;
import velrondevs.botania.registry.BotaniaItems;
import velrondevs.botania.registry.BotaniaSounds;
import velrondevs.botania.xplat.BotaniaConfig;
import velrondevs.botania.xplat.XplatAbstractions;

import java.util.*;
import java.util.function.Supplier;

import static velrondevs.botania.common.helper.PlayerHelper.isTruePlayer;
import static velrondevs.botania.common.lib.ResourceLocationHelper.prefix;

public class GaiaGuardianEntity extends Mob {
	public static final float ARENA_RANGE = 12F;
	public static final int ARENA_HEIGHT = 5;
	public static final int ARENA_DEPTH = 2;
	/** Range around the beacon in which players take part in the fight (and hear the fight music). */
	public static final float ARENA_PLAYER_RANGE = ARENA_RANGE * 1.25F;
	/** Scoreboard tag put on mobs spawned by the Guardian, so that their targeting can be limited to the arena. */
	public static final String ARENA_MOB_TAG = "botania_gaia_arena_mob";

	private static final int SPAWN_TICKS = 160;
	public static final float MAX_HP = 320F;
	public static final Supplier<IMultiblock> ARENA_MULTIBLOCK = Suppliers.memoize(() -> {
		var beaconBase = PatchouliAPI.get().predicateMatcher(Blocks.IRON_BLOCK,
				state -> state.is(BlockTags.BEACON_BASE_BLOCKS));
		return PatchouliAPI.get().makeMultiblock(
				new String[][] {
						{
								"P_______P",
								"_________",
								"_________",
								"_________",
								"_________",
								"_________",
								"_________",
								"_________",
								"P_______P",
						},
						{
								"_________",
								"_________",
								"_________",
								"_________",
								"____B____",
								"_________",
								"_________",
								"_________",
								"_________",
						},
						{
								"_________",
								"_________",
								"_________",
								"___III___",
								"___I0I___",
								"___III___",
								"_________",
								"_________",
								"_________",
						}
				},
				'P', BotaniaBlocks.gaiaPylon,
				'B', Blocks.BEACON,
				'I', beaconBase,
				'0', beaconBase
		);
	});

	private static final int MOB_SPAWN_START_TICKS = 20;
	private static final int MOB_SPAWN_END_TICKS = 80;
	private static final int MOB_SPAWN_BASE_TICKS = 800;
	private static final int MOB_SPAWN_TICKS = MOB_SPAWN_BASE_TICKS + MOB_SPAWN_START_TICKS + MOB_SPAWN_END_TICKS;
	private static final int MOB_SPAWN_WAVES = 10;
	private static final int MOB_SPAWN_WAVE_TIME = MOB_SPAWN_BASE_TICKS / MOB_SPAWN_WAVES;
	private static final int DEFAULT_DAMAGE_CAP = 10000;

	private static final String TAG_INVUL_TIME = "invulTime";
	private static final String TAG_AGGRO = "aggro";
	private static final String TAG_SOURCE_X = "sourceX";
	private static final String TAG_SOURCE_Y = "sourceY";
	private static final String TAG_SOURCE_Z = "sourcesZ";
	private static final String TAG_MOB_SPAWN_TICKS = "mobSpawnTicks";
	private static final String TAG_HARD_MODE = "hardMode";
	private static final String TAG_PLAYER_COUNT = "playerCount";
	private static final TagKey<Block> BLACKLIST = BotaniaTags.Blocks.GAIA_BREAK_BLACKLIST;

	private static final EntityDataAccessor<Integer> INVUL_TIME = SynchedEntityData.defineId(GaiaGuardianEntity.class, EntityDataSerializers.INT);

	private static final int PYLON_OFFSET = 4;
	private static final List<BlockPos> PYLON_LOCATIONS = ImmutableList.of(
			new BlockPos(PYLON_OFFSET, 1, PYLON_OFFSET),
			new BlockPos(PYLON_OFFSET, 1, -PYLON_OFFSET),
			new BlockPos(-PYLON_OFFSET, 1, PYLON_OFFSET),
			new BlockPos(-PYLON_OFFSET, 1, -PYLON_OFFSET)
	);

	/** Active fights, used by the music, by the beacon (it is disabled during the fight) and by the arena checks. */
	private static final Map<GaiaGuardianEntity, GaiaFightData> SERVER_GAIA_FIGHTS = new WeakHashMap<>();
	private static final Map<GaiaGuardianEntity, GaiaFightData> CLIENT_GAIA_FIGHTS = new WeakHashMap<>();

	private static final List<Identifier> CHEATY_BLOCKS = Arrays.asList(
			Identifier.fromNamespaceAndPath("openblocks", "beartrap"),
			Identifier.fromNamespaceAndPath("thaumictinkerer", "magnet")
	);

	private boolean spawnLandmines = false;
	private boolean spawnPixies = false;
	private boolean anyWithArmor = false;
	private boolean aggro = false;
	private int tpDelay = 0;
	private int mobSpawnTicks = 0;
	private int playerCount = 0;
	private boolean hardMode = false;
	private BlockPos source = ManaBurst.NO_SOURCE;
	private final List<UUID> playersWhoAttacked = new ArrayList<>();
	private final ServerBossEvent bossInfo = (ServerBossEvent) new ServerBossEvent(UUID.randomUUID(), BotaniaEntities.DOPPLEGANGER.getDescription(), BossEvent.BossBarColor.PINK, BossEvent.BossBarOverlay.PROGRESS).setCreateWorldFog(true);
	private UUID bossInfoUUID = bossInfo.getId();
	public Player trueKiller = null;

	public GaiaGuardianEntity(EntityType<GaiaGuardianEntity> type, Level world) {
		super(type, world);
		xpReward = 825;
		if (world.isClientSide()) {
			Proxy.INSTANCE.addBoss(this);
		}
	}

	public static boolean spawn(Player player, ItemStack stack, Level world, BlockPos pos, boolean hard) {

		if (!(world.getBlockEntity(pos) instanceof BeaconBlockEntity) ||
				!isTruePlayer(player) ||
				countGaiaGuardiansAround(world, pos) > 0) {
			return false;
		}

		if (world.getDifficulty() == Difficulty.PEACEFUL) {
			if (!world.isClientSide()) {
				player.sendSystemMessage(Component.translatable("botaniamisc.peacefulNoob").withStyle(ChatFormatting.RED));
			}
			return false;
		}

		List<BlockPos> invalidPylonBlocks = checkPylons(world, pos);
		if (!invalidPylonBlocks.isEmpty()) {
			if (world.isClientSide()) {
				warnInvalidBlocks(world, invalidPylonBlocks);
			} else {
				player.sendSystemMessage(Component.translatable("botaniamisc.needsCatalysts").withStyle(ChatFormatting.RED));
			}

			return false;
		}

		List<BlockPos> invalidArenaBlocks = checkArena(world, pos);
		if (!invalidArenaBlocks.isEmpty()) {
			if (world.isClientSide()) {
				warnInvalidBlocks(world, invalidArenaBlocks);
			} else {
				XplatAbstractions.INSTANCE.sendToPlayer(player, new BotaniaEffectPacket(EffectType.ARENA_INDICATOR, pos.getX(), pos.getY(), pos.getZ()));

				player.sendSystemMessage(Component.translatable("botaniamisc.badArena").withStyle(ChatFormatting.RED));
			}

			return false;
		}

		if (!world.isClientSide()) {
			stack.shrink(1);

			GaiaGuardianEntity e = BotaniaEntities.DOPPLEGANGER.create(world, EntitySpawnReason.EVENT);
			e.setPos(pos.getX() + 0.5, pos.getY() + 3, pos.getZ() + 0.5);
			e.setInvulTime(SPAWN_TICKS);
			e.setHealth(1F);
			e.bossInfo.setProgress(0.0f);
			e.source = pos;
			e.mobSpawnTicks = MOB_SPAWN_TICKS;
			e.hardMode = hard;

			List<Player> playersAround = e.getPlayersAround();
			int playerCount = playersAround.size();
			e.playerCount = playerCount;

			float healthMultiplier = 1;
			if (playerCount > 1) {
				healthMultiplier += playerCount * 0.25F;
			}
			e.getAttribute(Attributes.MAX_HEALTH).setBaseValue(MAX_HP * healthMultiplier);

			if (hard) {
				e.getAttribute(Attributes.ARMOR).setBaseValue(15);
			}

			e.playSound(BotaniaSounds.gaiaSummon, 1F, 1F);
			e.finalizeSpawn((ServerLevelAccessor) world, ((ServerLevelAccessor) world).getCurrentDifficultyAt(e.blockPosition()), EntitySpawnReason.EVENT, null);
			world.addFreshEntity(e);

			e.updateGaiaFight();

			for (Player nearbyPlayer : playersAround) {
				if (nearbyPlayer instanceof ServerPlayer serverPlayer) {
					CriteriaTriggers.SUMMONED_ENTITY.trigger(serverPlayer, e);
				}
			}
		}

		return true;
	}

	private static List<BlockPos> checkPylons(Level world, BlockPos beaconPos) {
		List<BlockPos> invalidPylonBlocks = new ArrayList<>();

		for (BlockPos coords : PYLON_LOCATIONS) {
			BlockPos pos_ = beaconPos.offset(coords);

			BlockState state = world.getBlockState(pos_);
			if (!state.is(BotaniaBlocks.gaiaPylon)) {
				invalidPylonBlocks.add(pos_);
			}
		}

		return invalidPylonBlocks;
	}

	/**
	 * Checks if a block position in the arena must be free of obstructions. The parameters are relative to the block
	 * position of the beacon.
	 */
	private static boolean locationMustBeClear(int relX, int relY, int relZ) {
		// The beacon block itself is fine
		if (relX == 0 && relY == 0 && relZ == 0) {
			return false;
		}

		// The floor and everything above the maximum height are not checked
		if (relY < 0 || relY > ARENA_HEIGHT) {
			return false;
		}

		// A 3x3 column around each pylon is not checked either, to allow for decorations
		int pylonDistanceX = Math.abs(Math.abs(relX) - PYLON_OFFSET);
		int pylonDistanceZ = Math.abs(Math.abs(relZ) - PYLON_OFFSET);
		if (pylonDistanceX <= 1 && pylonDistanceZ <= 1) {
			return false;
		}

		// Positions outside of the circle are not part of the arena
		return MathHelper.pointDistancePlane(relX, relZ, 0, 0) <= ARENA_RANGE;
	}

	/**
	 * Blocks that may be present in the arena even where it must be clear: blacklisted blocks and blocks without collision.
	 */
	private static boolean isBlockAllowed(Level world, BlockState state, BlockPos pos) {
		return state.is(BLACKLIST) || state.getCollisionShape(world, pos).isEmpty();
	}

	private static List<BlockPos> checkArena(Level world, BlockPos beaconPos) {
		List<BlockPos> trippedPositions = new ArrayList<>();

		// The beacon must be active (have a pyramid and a beam) for the fight to start
		Optional<BeaconBlockEntity> beacon = world.getBlockEntity(beaconPos, BlockEntityType.BEACON);
		if (beacon.isEmpty()) {
			trippedPositions.add(beaconPos);
		} else if (((BeaconBlockEntityAccessor) beacon.get()).botania_getLevels() <= 0
				|| beacon.get().getBeamSections().isEmpty()) {
			trippedPositions.add(beaconPos);
			trippedPositions.add(beaconPos.above());
			trippedPositions.add(beaconPos.above(2));
		}

		int range = (int) Math.ceil(ARENA_RANGE);
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

		for (int x = -range; x <= range; x++) {
			for (int z = -range; z <= range; z++) {
				if (MathHelper.pointDistancePlane(x, z, 0, 0) > ARENA_RANGE) {
					continue;
				}

				boolean hasFloor = false;

				for (int y = -ARENA_DEPTH; y <= ARENA_HEIGHT; y++) {
					pos.setWithOffset(beaconPos, x, y, z);

					BlockState state = world.getBlockState(pos);
					boolean isSolidBlock = !state.getCollisionShape(world, pos).isEmpty();

					if (y < 0 && isSolidBlock) {
						hasFloor = true;
					}

					if (y == 0 && !hasFloor) {
						trippedPositions.add(pos.immutable().below());
					}

					if (locationMustBeClear(x, y, z) && !isBlockAllowed(world, state, pos)) {
						trippedPositions.add(pos.immutable());
					}
				}
			}
		}

		return trippedPositions;
	}

	private static void warnInvalidBlocks(Level world, Iterable<BlockPos> invalidPositions) {
		WispParticleData data = WispParticleData.wisp(0.5F, 1, 0.2F, 0.2F, 8, false);
		for (BlockPos pos_ : invalidPositions) {
			world.addParticle(data, pos_.getX() + 0.5, pos_.getY() + 0.5, pos_.getZ() + 0.5, 0, 0, 0);
		}
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new FloatGoal(this));
		goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, ARENA_RANGE * 1.5F));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(INVUL_TIME, 0);
	}

	public int getInvulTime() {
		return entityData.get(INVUL_TIME);
	}

	public BlockPos getSource() {
		return source;
	}

	public void setInvulTime(int time) {
		entityData.set(INVUL_TIME, time);
	}

	@Override
	public void addAdditionalSaveData(ValueOutput cmp) {
		super.addAdditionalSaveData(cmp);
		cmp.putInt(TAG_INVUL_TIME, getInvulTime());
		cmp.putBoolean(TAG_AGGRO, aggro);
		cmp.putInt(TAG_MOB_SPAWN_TICKS, mobSpawnTicks);

		cmp.putInt(TAG_SOURCE_X, source.getX());
		cmp.putInt(TAG_SOURCE_Y, source.getY());
		cmp.putInt(TAG_SOURCE_Z, source.getZ());

		cmp.putBoolean(TAG_HARD_MODE, hardMode);
		cmp.putInt(TAG_PLAYER_COUNT, playerCount);
	}

	@Override
	public void readAdditionalSaveData(ValueInput cmp) {
		super.readAdditionalSaveData(cmp);
		setInvulTime(cmp.getIntOr(TAG_INVUL_TIME, 0));
		aggro = cmp.getBooleanOr(TAG_AGGRO, false);
		mobSpawnTicks = cmp.getIntOr(TAG_MOB_SPAWN_TICKS, 0);

		int x = cmp.getIntOr(TAG_SOURCE_X, 0);
		int y = cmp.getIntOr(TAG_SOURCE_Y, 0);
		int z = cmp.getIntOr(TAG_SOURCE_Z, 0);
		source = new BlockPos(x, y, z);

		hardMode = cmp.getBooleanOr(TAG_HARD_MODE, false);
		playerCount = cmp.getIntOr(TAG_PLAYER_COUNT, 1);

		if (this.hasCustomName()) {
			this.bossInfo.setName(this.getDisplayName());
		}
	}

	@Override
	public void setCustomName(@Nullable Component name) {
		super.setCustomName(name);
		this.bossInfo.setName(this.getDisplayName());
	}

	@Override
	public void heal(float amount) {
		if (getInvulTime() == 0) {
			super.heal(amount);
		}
	}

	@Override
	public void kill(ServerLevel level) {
		this.setHealth(0.0F);
	}

	@Override
	public boolean hurtServer(ServerLevel level, @NotNull DamageSource source, float amount) {
		Entity e = source.getEntity();
		if (e instanceof Player player && isTruePlayer(e) && getInvulTime() == 0) {

			if (!playersWhoAttacked.contains(player.getUUID())) {
				playersWhoAttacked.add(player.getUUID());
			}

			return super.hurtServer(level, source, Math.min(damageCap(), amount));
		}

		return false;
	}

	@Override
	protected void actuallyHurt(ServerLevel level, @NotNull DamageSource source, float amount) {
		super.actuallyHurt(level, source, Math.min(damageCap(), amount));

		Entity attacker = source.getDirectEntity();
		if (attacker != null) {
			Vec3 thisVector = VecHelper.fromEntityCenter(this);
			Vec3 playerVector = VecHelper.fromEntityCenter(attacker);
			Vec3 motionVector = thisVector.subtract(playerVector).normalize().scale(0.75);

			if (getHealth() > 0) {
				setDeltaMovement(-motionVector.x, 0.5, -motionVector.z);
				tpDelay = 4;
				spawnPixies = true;
			}
		}
		invulnerableTime = Math.max(invulnerableTime, 20);
	}

	private static float damageCap() {
		var config = BotaniaConfig.common();
		return config == null ? DEFAULT_DAMAGE_CAP : config.gaiaDamageCap();
	}

	@Override
	protected float getDamageAfterArmorAbsorb(DamageSource source, float damage) {
		return super.getDamageAfterArmorAbsorb(source, Math.min(damageCap(), damage));
	}

	@Override
	public void die(@NotNull DamageSource source) {
		super.die(source);
		updateGaiaFight();
		LivingEntity lastAttacker = getKillCredit();

		if (!level().isClientSide()) {
			releaseArenaMobs();

			for (UUID u : playersWhoAttacked) {
				Player player = level().getPlayerByUUID(u);
				if (!isTruePlayer(player)) {
					continue;
				}
				DamageSource currSource = player == lastAttacker ? source : player.damageSources().playerAttack(player);
				if (player != lastAttacker) {

					CriteriaTriggers.PLAYER_KILLED_ENTITY.trigger((ServerPlayer) player, this, currSource);
				}
				if (!anyWithArmor) {
					GaiaGuardianNoArmorTrigger.INSTANCE.trigger((ServerPlayer) player, this, currSource);
				}
			}

			for (Player player : getPlayersAround()) {
				if (player.getEffect(MobEffects.WITHER) != null) {
					player.removeEffect(MobEffects.WITHER);
				}
			}

			for (PixieEntity pixie : level().getEntitiesOfClass(PixieEntity.class, getArenaBB(getSource()), p -> p.isAlive() && p.getPixieType() == 1)) {
				pixie.spawnAnim();
				pixie.discard();
			}
			for (MagicLandmineEntity landmine : level().getEntitiesOfClass(MagicLandmineEntity.class, getArenaBB(getSource()))) {
				landmine.discard();
			}
		}

		playSound(BotaniaSounds.gaiaDeath, 1F, (1F + (level().getRandom().nextFloat() - level().getRandom().nextFloat()) * 0.2F) * 0.7F);
		level().addParticle(ParticleTypes.EXPLOSION_EMITTER, getX(), getY(), getZ(), 1D, 0D, 0D);
	}

	@Override
	public boolean removeWhenFarAway(double dist) {
		return false;
	}

	private ResourceKey<LootTable> getGaiaLootTable() {
		return ResourceKey.create(Registries.LOOT_TABLE, prefix(hardMode ? "gaia_guardian_2" : "gaia_guardian"));
	}

	@Override
	protected void dropFromLootTable(ServerLevel level, @NotNull DamageSource source, boolean wasRecentlyHit) {
		if (mobSpawnTicks > 0) {
			return;
		}

		if (wasRecentlyHit && isTruePlayer(source.getEntity())) {
			trueKiller = (Player) source.getEntity();
		}

		for (UUID u : playersWhoAttacked) {
			Player player = level().getPlayerByUUID(u);
			if (!isTruePlayer(player)) {
				continue;
			}

			EntityReference<Player> saveLastAttacker = lastHurtByPlayer;
			Vec3 savePos = position();

			lastHurtByPlayer = EntityReference.of(player);

			setPos(player.getX(), player.getY(), player.getZ());
			super.dropFromLootTable(level, player.damageSources().playerAttack(player), wasRecentlyHit, getGaiaLootTable());
			setPos(savePos.x(), savePos.y(), savePos.z());
			lastHurtByPlayer = saveLastAttacker;
		}

		trueKiller = null;
	}

	@Override
	public void remove(RemovalReason reason) {
		if (level().isClientSide()) {
			Proxy.INSTANCE.removeBoss(this);
		}
		super.remove(reason);
		updateGaiaFight();
	}

	public List<Player> getPlayersAround() {
		return PlayerHelper.getRealPlayersIn(level(), getArenaBB(source));
	}

	public int getPlayerCount() {
		return playerCount;
	}

	private static int countGaiaGuardiansAround(Level world, BlockPos source) {
		List<GaiaGuardianEntity> l = world.getEntitiesOfClass(GaiaGuardianEntity.class, getArenaBB(source));
		return l.size();
	}

	@NotNull
	private static AABB getArenaBB(@NotNull BlockPos source) {
		double range = 15.0;
		return new AABB(source.getX() + 0.5 - range, source.getY() + 0.5 - range, source.getZ() + 0.5 - range, source.getX() + 0.5 + range, source.getY() + 0.5 + range, source.getZ() + 0.5 + range);
	}

	private void particles() {
		for (int i = 0; i < 360; i += 8) {
			float r = 0.6F;
			float g = 0F;
			float b = 0.2F;
			float m = 0.15F;
			float mv = 0.35F;

			float rad = i * (float) Math.PI / 180F;
			double x = source.getX() + 0.5 - Math.cos(rad) * ARENA_RANGE;
			double y = source.getY() + 0.5;
			double z = source.getZ() + 0.5 - Math.sin(rad) * ARENA_RANGE;

			WispParticleData data = WispParticleData.wisp(0.5F, r, g, b);
			level().addParticle(data, x, y, z, (float) (Math.random() - 0.5F) * m, (float) (Math.random() - 0.5F) * mv, (float) (Math.random() - 0.5F) * m);
		}

		if (getInvulTime() > 10) {
			Vec3 pos = VecHelper.fromEntityCenter(this).subtract(0, 0.2, 0);
			for (BlockPos arr : PYLON_LOCATIONS) {
				Vec3 pylonPos = new Vec3(source.getX() + arr.getX(), source.getY() + arr.getY(), source.getZ() + arr.getZ());
				double worldTime = tickCount;
				worldTime /= 5;

				float rad = 0.75F + (float) Math.random() * 0.05F;
				double xp = pylonPos.x + 0.5 + Math.cos(worldTime) * rad;
				double zp = pylonPos.z + 0.5 + Math.sin(worldTime) * rad;

				Vec3 partPos = new Vec3(xp, pylonPos.y, zp);
				Vec3 mot = pos.subtract(partPos).scale(0.04);

				float r = 0.7F + (float) Math.random() * 0.3F;
				float g = (float) Math.random() * 0.3F;
				float b = 0.7F + (float) Math.random() * 0.3F;

				WispParticleData data = WispParticleData.wisp(0.25F + (float) Math.random() * 0.1F, r, g, b, 1);
				level().addParticle(data, partPos.x, partPos.y, partPos.z, 0, -(-0.075F - (float) Math.random() * 0.015F), 0);
				WispParticleData data1 = WispParticleData.wisp(0.4F, r, g, b);
				level().addParticle(data1, partPos.x, partPos.y, partPos.z, (float) mot.x, (float) mot.y, (float) mot.z);
			}
		}
	}

	private void smashBlocksAround(int centerX, int centerY, int centerZ, int radius) {
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dy = -radius; dy <= radius + 1; dy++) {
				for (int dz = -radius; dz <= radius; dz++) {
					int x = centerX + dx;
					int y = centerY + dy;
					int z = centerZ + dz;

					BlockPos pos = new BlockPos(x, y, z);
					BlockState state = level().getBlockState(pos);
					Block block = state.getBlock();

					if (state.getDestroySpeed(level(), pos) == -1) {
						continue;
					}

					if (CHEATY_BLOCKS.contains(BuiltInRegistries.BLOCK.getKey(block))) {
						level().destroyBlock(pos, true);
					} else if (locationMustBeClear(x - source.getX(), y - source.getY(), z - source.getZ())
							&& !isBlockAllowed(level(), state, pos)) {
						level().destroyBlock(pos, true);
					}
				}
			}
		}
	}

	private void keepInsideArena(Player player) {
		if (MathHelper.pointDistanceSpace(player.getX(), player.getY(), player.getZ(), source.getX() + 0.5, source.getY() + 0.5, source.getZ() + 0.5) >= ARENA_RANGE) {
			Vec3 sourceVector = new Vec3(source.getX() + 0.5, source.getY() + 0.5, source.getZ() + 0.5);
			Vec3 playerVector = VecHelper.fromEntityCenter(player);
			Vec3 motion = sourceVector.subtract(playerVector).normalize();

			player.setDeltaMovement(motion.x, 0.2, motion.z);
			player.hurtMarked = true;
		}
	}

	private void spawnMobs(List<Player> players) {
		for (int pl = 0; pl < playerCount; pl++) {
			for (int i = 0; i < 3 + level().getRandom().nextInt(2); i++) {
				Mob entity = switch (level().getRandom().nextInt(3)) {
					case 0 -> {
						if (level().getRandom().nextInt(hardMode ? 3 : 12) == 0) {
							yield EntityType.WITCH.create(level(), EntitySpawnReason.MOB_SUMMONED);
						}
						yield EntityType.ZOMBIE.create(level(), EntitySpawnReason.MOB_SUMMONED);
					}
					case 1 -> {
						if (level().getRandom().nextInt(8) == 0) {
							yield EntityType.WITHER_SKELETON.create(level(), EntitySpawnReason.MOB_SUMMONED);
						}
						yield EntityType.SKELETON.create(level(), EntitySpawnReason.MOB_SUMMONED);
					}
					case 2 -> {
						if (!players.isEmpty()) {
							for (int j = 0; j < 1 + level().getRandom().nextInt(hardMode ? 8 : 5); j++) {
								PixieEntity pixie = new PixieEntity(level());
								pixie.setProps(players.get(random.nextInt(players.size())), this, 1, 8);
								pixie.setPos(getX() + getBbWidth() / 2, getY() + 2, getZ() + getBbWidth() / 2);
								pixie.finalizeSpawn((ServerLevelAccessor) level(), ((ServerLevelAccessor) level()).getCurrentDifficultyAt(pixie.blockPosition()),
										EntitySpawnReason.MOB_SUMMONED, null);
								level().addFreshEntity(pixie);
							}
						}
						yield null;
					}
					default -> null;
				};

				if (entity != null) {
					if (!entity.fireImmune()) {
						entity.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 600, 0));
					}
					float range = 6F;
					entity.setPos(getX() + 0.5 + Math.random() * range - range / 2, getY() - 1,
							getZ() + 0.5 + Math.random() * range - range / 2);
					entity.finalizeSpawn((ServerLevelAccessor) level(), ((ServerLevelAccessor) level()).getCurrentDifficultyAt(entity.blockPosition()),
							EntitySpawnReason.MOB_SUMMONED, null);
					if (entity instanceof WitherSkeleton && hardMode) {
						entity.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(BotaniaItems.elementiumSword));
					}
					limitMobToArena(entity);
					level().addFreshEntity(entity);
				}
			}
		}
	}

	@Override
	public void aiStep() {
		super.aiStep();

		int invul = getInvulTime();

		if (level().isClientSide()) {
			particles();
			Player player = Proxy.INSTANCE.getClientPlayer();
			if (getPlayersAround().contains(player)) {
				player.getAbilities().flying &= player.getAbilities().instabuild;
			}
			return;
		}

		bossInfo.setProgress(getHealth() / getMaxHealth());

		if (isPassenger()) {
			stopRiding();
		}

		if (level().getDifficulty() == Difficulty.PEACEFUL) {
			releaseArenaMobs();
			discard();
			return;
		}

		smashBlocksAround(Mth.floor(getX()), Mth.floor(getY()), Mth.floor(getZ()), 1);

		List<Player> players = getPlayersAround();

		if (players.isEmpty() && !level().players().isEmpty()) {
			releaseArenaMobs();
			discard();
		} else {
			for (Player player : players) {
				for (EquipmentSlot e : EquipmentSlot.values()) {
					if (e.getType() == EquipmentSlot.Type.HUMANOID_ARMOR && !player.getItemBySlot(e).isEmpty()) {
						anyWithArmor = true;
						break;
					}
				}

				if (player.isSleeping()) {
					player.stopSleeping();
				}

				keepInsideArena(player);
				player.getAbilities().flying &= player.getAbilities().instabuild;
			}
		}

		if (!isAlive() || players.isEmpty()) {
			return;
		}

		if (!SERVER_GAIA_FIGHTS.containsKey(this)) {
			updateGaiaFight();
		}

		if (tickCount % 5 == 0) {
			keepArenaMobsInsideArena();
		}

		boolean spawnMissiles = hardMode && tickCount % 15 < 4;

		if (invul > 0 && mobSpawnTicks == MOB_SPAWN_TICKS) {
			if (invul < SPAWN_TICKS) {
				if (invul > SPAWN_TICKS / 2 && level().getRandom().nextInt(SPAWN_TICKS - invul + 1) == 0) {
					for (int i = 0; i < 2; i++) {
						spawnAnim();
					}
				}
			}

			setHealth(getHealth() + (getMaxHealth() - 1F) / SPAWN_TICKS);
			setInvulTime(invul - 1);

			setDeltaMovement(getDeltaMovement().x(), 0, getDeltaMovement().z());
		} else {
			if (aggro) {
				boolean dying = getHealth() / getMaxHealth() < 0.2;
				if (dying && mobSpawnTicks > 0) {
					setDeltaMovement(Vec3.ZERO);

					int reverseTicks = MOB_SPAWN_TICKS - mobSpawnTicks;
					if (reverseTicks < MOB_SPAWN_START_TICKS) {
						setDeltaMovement(getDeltaMovement().x(), 0.2, getDeltaMovement().z());
						setInvulTime(invul + 1);
					}

					if (reverseTicks > MOB_SPAWN_START_TICKS * 2 && mobSpawnTicks > MOB_SPAWN_END_TICKS && mobSpawnTicks % MOB_SPAWN_WAVE_TIME == 0) {
						spawnMobs(players);

						if (hardMode && tickCount % 3 < 2) {
							for (int i = 0; i < playerCount; i++) {
								spawnMissile();
							}
							spawnMissiles = false;
						}
					}

					mobSpawnTicks--;
					tpDelay = 10;
				} else if (tpDelay > 0) {
					if (invul > 0) {
						setInvulTime(invul - 1);
					}

					tpDelay--;
					if (tpDelay == 0 && getHealth() > 0) {
						teleportRandomly();

						if (spawnLandmines) {
							int count = dying && hardMode ? 7 : 6;
							for (int i = 0; i < count; i++) {
								int x = source.getX() - 10 + random.nextInt(20);
								int y = (int) players.get(random.nextInt(players.size())).getY();
								int z = source.getZ() - 10 + random.nextInt(20);

								MagicLandmineEntity landmine = BotaniaEntities.MAGIC_LANDMINE.create(level(), EntitySpawnReason.MOB_SUMMONED);
								landmine.setPos(x + 0.5, y, z + 0.5);
								landmine.summoner = this;
								level().addFreshEntity(landmine);
							}

						}

						for (int pl = 0; pl < playerCount; pl++) {
							for (int i = 0; i < (spawnPixies ? level().getRandom().nextInt(hardMode ? 6 : 3) : 1); i++) {
								PixieEntity pixie = new PixieEntity(level());
								pixie.setProps(players.get(random.nextInt(players.size())), this, 1, 8);
								pixie.setPos(getX() + getBbWidth() / 2, getY() + 2, getZ() + getBbWidth() / 2);
								pixie.finalizeSpawn((ServerLevelAccessor) level(), ((ServerLevelAccessor) level()).getCurrentDifficultyAt(pixie.blockPosition()),
										EntitySpawnReason.MOB_SUMMONED, null);
								level().addFreshEntity(pixie);
							}
						}

						tpDelay = hardMode ? dying ? 35 : 45 : dying ? 40 : 60;
						spawnLandmines = true;
						spawnPixies = false;
					}
				} else {

					tpDelay = 30;
				}

				if (spawnMissiles) {
					spawnMissile();
				}
			} else {
				tpDelay = 30;
				aggro = true;
			}
		}
	}

	@Override
	public boolean canTeleport(Level from, Level to) {
		return false;
	}

	@Override
	public void startSeenByPlayer(ServerPlayer player) {
		super.startSeenByPlayer(player);
		bossInfo.addPlayer(player);
	}

	@Override
	public void stopSeenByPlayer(ServerPlayer player) {
		super.stopSeenByPlayer(player);
		bossInfo.removePlayer(player);
	}

	@Override
	protected void pushEntities() {
		if (getInvulTime() == 0) {
			super.pushEntities();
		}
	}

	@Override
	public boolean isPushable() {
		return super.isPushable() && getInvulTime() == 0;
	}

	private void spawnMissile() {
		MagicMissileEntity missile = new MagicMissileEntity(this, true);
		missile.setPos(getX() + (Math.random() - 0.5 * 0.1), getY() + 2.4 + (Math.random() - 0.5 * 0.1), getZ() + (Math.random() - 0.5 * 0.1));
		if (missile.findTarget()) {
			playSound(BotaniaSounds.missile, 1F, 0.8F + (float) Math.random() * 0.2F);
			level().addFreshEntity(missile);
		}
	}

	private void teleportRandomly() {

		double oldX = getX(), oldY = getY(), oldZ = getZ();
		double newX, newY = source.getY(), newZ;
		int tries = 0;

		do {
			newX = source.getX() + (random.nextDouble() - .5) * ARENA_RANGE;
			newZ = source.getZ() + (random.nextDouble() - .5) * ARENA_RANGE;
			tries++;

		} while (tries < 50 && MathHelper.pointDistanceSpace(newX, newY, newZ, source.getX(), source.getY(), source.getZ()) > 12);

		if (tries == 50) {

			newX = source.getX() + .5;
			newY = source.getY() + 1.6;
			newZ = source.getZ() + .5;
		}

		BlockPos tentativeFloorPos = BlockPos.containing(newX, newY - 1, newZ);
		if (level().getBlockState(tentativeFloorPos).getCollisionShape(level(), tentativeFloorPos).isEmpty()) {
			newY--;
		}

		teleportTo(newX, newY, newZ);

		level().playSound(null, oldX, oldY, oldZ, BotaniaSounds.gaiaTeleport, this.getSoundSource(), 1F, 1F);
		this.playSound(BotaniaSounds.gaiaTeleport, 1F, 1F);

		var random = getRandom();

		int particleCount = 128;
		for (int i = 0; i < particleCount; ++i) {
			double progress = i / (double) (particleCount - 1);
			float vx = (random.nextFloat() - 0.5F) * 0.2F;
			float vy = (random.nextFloat() - 0.5F) * 0.2F;
			float vz = (random.nextFloat() - 0.5F) * 0.2F;
			double px = oldX + (newX - oldX) * progress + (random.nextDouble() - 0.5D) * getBbWidth() * 2.0D;
			double py = oldY + (newY - oldY) * progress + random.nextDouble() * getBbHeight();
			double pz = oldZ + (newZ - oldZ) * progress + (random.nextDouble() - 0.5D) * getBbWidth() * 2.0D;
			level().addParticle(ParticleTypes.PORTAL, px, py, pz, vx, vy, vz);
		}

		Vec3 oldPosVec = new Vec3(oldX, oldY + getBbHeight() / 2, oldZ);
		Vec3 newPosVec = new Vec3(newX, newY + getBbHeight() / 2, newZ);

		if (oldPosVec.distanceToSqr(newPosVec) > 1) {

			for (Player player : getPlayersAround()) {
				boolean hit = player.getBoundingBox().inflate(0.25).clip(oldPosVec, newPosVec)
						.isPresent();
				if (hit) {
					player.hurt(damageSources().mobAttack(this), 6);
				}
			}

			int breakSteps = (int) oldPosVec.distanceTo(newPosVec);
			if (breakSteps >= 2) {
				for (int i = 0; i < breakSteps; i++) {
					float progress = i / (float) (breakSteps - 1);
					int breakX = Mth.floor(oldX + (newX - oldX) * progress);
					int breakY = Mth.floor(oldY + (newY - oldY) * progress);
					int breakZ = Mth.floor(oldZ + (newZ - oldZ) * progress);

					smashBlocksAround(breakX, breakY, breakZ, 1);
				}
			}
		}
	}

	public UUID getBossInfoUuid() {
		return bossInfoUUID;
	}

	public boolean isHardMode() {
		return hardMode;
	}
	public void readSpawnData(int playerCount, boolean hardMode, BlockPos source, UUID bossInfoUUID) {
		this.playerCount = playerCount;
		this.hardMode = hardMode;
		this.source = source;
		this.bossInfoUUID = bossInfoUUID;
		// the fight music is picked by the client's music manager while the player is inside of the arena
		updateGaiaFight();
	}

	@Override
	public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity serverEntity) {
		return (Packet<ClientGamePacketListener>) XplatAbstractions.INSTANCE.toVanillaClientboundPacket(
				new SpawnGaiaGuardianPacket(new ClientboundAddEntityPacket(this, serverEntity), playerCount, hardMode, source, bossInfoUUID));
	}

	@Override
	public boolean canBeLeashed() {
		return false;
	}

	public record GaiaFightData(BlockPos arenaCenter, boolean hardMode) {}

	private static Map<GaiaGuardianEntity, GaiaFightData> getGaiaFightMap(Level level) {
		return level.isClientSide() ? CLIENT_GAIA_FIGHTS : SERVER_GAIA_FIGHTS;
	}

	/**
	 * Registers this guardian as an active fight, or unregisters it if it is not alive anymore.
	 */
	private void updateGaiaFight() {
		if (isAlive() && !source.equals(ManaBurst.NO_SOURCE)) {
			getGaiaFightMap(level()).put(this, new GaiaFightData(source, hardMode));
		} else {
			getGaiaFightMap(level()).remove(this);
		}
	}

	@Nullable
	private static Map.Entry<GaiaGuardianEntity, GaiaFightData> getNearestGaiaFight(Level level, Vec3 pos) {
		double nearestDist = Double.POSITIVE_INFINITY;
		Map.Entry<GaiaGuardianEntity, GaiaFightData> nearest = null;
		for (Map.Entry<GaiaGuardianEntity, GaiaFightData> entry : getGaiaFightMap(level).entrySet()) {
			GaiaGuardianEntity guardian = entry.getKey();
			if (guardian == null || !guardian.isAlive() || guardian.level() != level) {
				continue;
			}
			double dist = entry.getValue().arenaCenter().distToCenterSqr(pos);
			if (dist < nearestDist) {
				nearestDist = dist;
				nearest = entry;
			}
		}
		return nearest;
	}

	/**
	 * Used by the beacon: the beacon of an active fight is turned off until the fight is over.
	 */
	public static boolean isGaiaFightBeacon(Level level, int x, int y, int z) {
		Map<GaiaGuardianEntity, GaiaFightData> fights = getGaiaFightMap(level);
		if (fights.isEmpty()) {
			return false;
		}
		BlockPos checkPos = new BlockPos(x, y, z);
		for (Map.Entry<GaiaGuardianEntity, GaiaFightData> entry : fights.entrySet()) {
			GaiaGuardianEntity guardian = entry.getKey();
			if (guardian != null && guardian.isAlive() && guardian.level() == level
					&& entry.getValue().arenaCenter().equals(checkPos)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Used by the music: if the player is inside of the arena of an active fight, returns whether it is the hard mode
	 * version, otherwise null.
	 */
	@Nullable
	public static Boolean isGaiaFightHardMode(Player player) {
		if (player.isSpectator() || !player.isAlive()) {
			return null;
		}
		Map.Entry<GaiaGuardianEntity, GaiaFightData> nearest = getNearestGaiaFight(player.level(), player.position());
		if (nearest == null) {
			return null;
		}
		GaiaFightData data = nearest.getValue();
		return data.arenaCenter().closerToCenterThan(player.position(), ARENA_PLAYER_RANGE) ? data.hardMode() : null;
	}

	private static boolean isInsideArena(BlockPos arenaCenter, Entity entity) {
		double dx = entity.getX() - (arenaCenter.getX() + 0.5);
		double dz = entity.getZ() - (arenaCenter.getZ() + 0.5);
		double dy = entity.getY() - arenaCenter.getY();
		return dx * dx + dz * dz <= ARENA_RANGE * ARENA_RANGE && dy >= -ARENA_DEPTH && dy <= ARENA_HEIGHT + 2;
	}

	/**
	 * Mobs spawned by the Guardian are not part of the fight, but they only care about what is inside of the arena.
	 */
	private void limitMobToArena(Mob mob) {
		BlockPos arenaCenter = source;
		mob.addTag(ARENA_MOB_TAG);
		mob.setHomeTo(arenaCenter, (int) ARENA_RANGE);

		var targetSelector = mob.targetSelector;
		targetSelector.removeAllGoals(goal -> goal instanceof NearestAttackableTargetGoal<?>);
		TargetingConditions.Selector inArena = (target, serverLevel) -> isInsideArena(arenaCenter, target);
		targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(mob, Player.class, 10, true, false, inArena));
	}

	/**
	 * Drops targets that are outside of the arena (also covers mobs that were reloaded during the fight).
	 */
	private void keepArenaMobsInsideArena() {
		for (Mob mob : level().getEntitiesOfClass(Mob.class, getArenaBB(source), m -> m.entityTags().contains(ARENA_MOB_TAG))) {
			LivingEntity target = mob.getTarget();
			if (target != null && !isInsideArena(source, target)) {
				mob.setTarget(null);
			}
		}
	}

	private void releaseArenaMobs() {
		for (Mob mob : level().getEntitiesOfClass(Mob.class, getArenaBB(source), m -> m.entityTags().contains(ARENA_MOB_TAG))) {
			mob.removeTag(ARENA_MOB_TAG);
			mob.clearHome();
		}
	}
}

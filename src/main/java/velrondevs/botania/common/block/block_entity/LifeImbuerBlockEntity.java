package velrondevs.botania.common.block.block_entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import velrondevs.botania.api.mana.ManaReceiver;
import velrondevs.botania.client.fx.WispParticleData;
import velrondevs.botania.common.internal_caps.LooniumComponent;
import velrondevs.botania.registry.BotaniaBlockEntities;
import velrondevs.botania.xplat.XplatAbstractions;

public class LifeImbuerBlockEntity extends BotaniaBlockEntity implements ManaReceiver {
	private static final String TAG_MANA = "mana";
	public static final int MAX_MANA = 160;
	private static final int MANA_PER_TICK = 6;

	private int mana = 0;

	public LifeImbuerBlockEntity(BlockPos pos, BlockState state) {
		super(BotaniaBlockEntities.SPAWNER_CLAW, pos, state);
	}

	/**
	 * Server side: called whenever the spawner below asks whether a player is nearby. If the imbuer has mana it keeps
	 * the spawner running; the mana is only consumed when no player is actually nearby.
	 *
	 * @return true if the imbuer is able to keep the spawner running this tick
	 */
	public boolean tryConsumeMana(boolean nearPlayer) {
		boolean canOperate = mana >= MANA_PER_TICK && level instanceof ServerLevel serverLevel
				&& serverLevel.getBlockState(getBlockPos().below()).is(Blocks.SPAWNER)
				&& serverLevel.isPositionEntityTicking(getBlockPos());
		if (canOperate && !nearPlayer) {
			receiveMana(-MANA_PER_TICK);
		}
		return canOperate;
	}

	/**
	 * Client side: particle effect while the imbuer is feeding the spawner below.
	 *
	 * @return true if the imbuer is running
	 */
	public boolean clientTickActive() {
		if (level == null || mana < MANA_PER_TICK || !level.getBlockState(getBlockPos().below()).is(Blocks.SPAWNER)) {
			return false;
		}
		receiveMana(-MANA_PER_TICK);
		if (Math.random() > 0.5) {
			BlockPos pos = getBlockPos();
			WispParticleData data = WispParticleData.wisp((float) Math.random() / 3F, 0.6F - (float) Math.random() * 0.3F, 0.1F, 0.6F - (float) Math.random() * 0.3F, 2F);
			level.addParticle(data, pos.getX() + 0.3 + Math.random() * 0.5, pos.getY() - 0.3 + Math.random() * 0.25, pos.getZ() + Math.random(), 0, -(-0.025F - 0.005F * (float) Math.random()), 0);
		}
		return true;
	}

	/**
	 * Mobs spawned by a spawner that runs on an imbuer's mana must not be removed instantly for being far away from
	 * every player, but they still despawn randomly when idle for too long (same slow despawn as Loonium mobs).
	 */
	public static void applySlowDespawn(ServerLevel level, BlockPos spawnerPos, Mob mob) {
		if (!level.getBlockState(spawnerPos).is(Blocks.SPAWNER)) {
			return;
		}
		LooniumComponent component = XplatAbstractions.INSTANCE.looniumComponent(mob);
		if (component != null) {
			component.setSlowDespawn(true);
		}
	}

	@Override
	public void writePacketNBT(CompoundTag cmp, HolderLookup.Provider registries) {
		cmp.putInt(TAG_MANA, mana);
	}

	@Override
	public void readPacketNBT(CompoundTag cmp, HolderLookup.Provider registries) {
		mana = cmp.getIntOr(TAG_MANA, 0);
	}

	@Override
	public Level getManaReceiverLevel() {
		return getLevel();
	}

	@Override
	public BlockPos getManaReceiverPos() {
		return getBlockPos();
	}

	@Override
	public int getCurrentMana() {
		return mana;
	}

	public int getMaxMana() {
		return MAX_MANA;
	}

	@Override
	public boolean isFull() {
		return mana >= MAX_MANA;
	}

	@Override
	public void receiveMana(int mana) {
		this.mana = Math.min(3 * MAX_MANA, this.mana + mana);
		if (level != null) {
			level.blockEntityChanged(worldPosition);
		}
	}

	@Override
	public boolean canReceiveManaFromBursts() {
		return true;
	}

}

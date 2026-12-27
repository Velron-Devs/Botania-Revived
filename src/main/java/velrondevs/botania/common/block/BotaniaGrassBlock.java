package velrondevs.botania.common.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import it.unimi.dsi.fastutil.objects.Object2IntArrayMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;

import net.minecraft.util.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.references.BlockIds;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SpreadingSnowyBlock;
import net.minecraft.world.level.block.state.BlockState;

import velrondevs.botania.client.fx.SparkleParticleData;
import velrondevs.botania.mixin.LivingEntityAccessor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Botania's grass variants. Like vanilla grass blocks and mycelium they spread onto nearby dirt and decay back to dirt
 * when covered or in the dark (see {@link SpreadingSnowyBlock}), and sheep can eat them.
 */
public class BotaniaGrassBlock extends SpreadingSnowyBlock {

	public enum Variant implements StringRepresentable {
		DRY,
		GOLDEN,
		VIVID,
		SCORCHED,
		INFUSED,
		MUTATED;

		@Override
		public String getSerializedName() {
			return name().toLowerCase(Locale.ROOT);
		}
	}

	public static final MapCodec<BotaniaGrassBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			StringRepresentable.fromEnum(Variant::values).fieldOf("variant").forGetter(BotaniaGrassBlock::getVariant),
			propertiesCodec()).apply(instance, BotaniaGrassBlock::new));

	/** Duration (ticks) of the regeneration an animal gets from eating infused grass. */
	public static final int INFUSED_EFFECT_DURATION = 160;

	/**
	 * Random (typically useless) effects mutated grass applies. No instant effects, event-centric effects (omens,
	 * darkness, etc.), wither (too dangerous) or glowing (too disruptive).
	 */
	public static final List<Holder<MobEffect>> RANDOM_EFFECTS = List.of(
			MobEffects.ABSORPTION, MobEffects.BLINDNESS, MobEffects.NAUSEA, MobEffects.STRENGTH,
			MobEffects.RESISTANCE, MobEffects.MINING_FATIGUE, MobEffects.HASTE, MobEffects.FIRE_RESISTANCE,
			MobEffects.HUNGER, MobEffects.INFESTED, MobEffects.INVISIBILITY, MobEffects.JUMP_BOOST, MobEffects.LEVITATION,
			MobEffects.LUCK, MobEffects.SLOWNESS, MobEffects.SPEED, MobEffects.NIGHT_VISION,
			MobEffects.OOZING, MobEffects.POISON, MobEffects.REGENERATION, MobEffects.SATURATION,
			MobEffects.SLOW_FALLING, MobEffects.UNLUCK, MobEffects.WATER_BREATHING, MobEffects.WEAKNESS,
			MobEffects.WEAVING, MobEffects.WIND_CHARGED);
	public static final Object2IntMap<Holder<MobEffect>> EFFECT_DURATIONS = Util.make(new Object2IntArrayMap<>(), map -> {
		map.defaultReturnValue(300);
		map.put(MobEffects.POISON, 45);
		map.put(MobEffects.LEVITATION, 10);
	});

	private final Variant variant;

	public BotaniaGrassBlock(Variant v, Properties builder) {
		super(builder, BlockIds.DIRT);
		this.variant = v;
	}

	public Variant getVariant() {
		return variant;
	}

	@Override
	protected MapCodec<? extends SpreadingSnowyBlock> codec() {
		return CODEC;
	}

	@Override
	public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource r) {
		switch (variant) {
			case SCORCHED:
				if (r.nextInt(80) == 0) {
					world.addParticle(ParticleTypes.FLAME, pos.getX() + r.nextFloat(), pos.getY() + 1.1, pos.getZ() + r.nextFloat(), 0, 0, 0);
				}
				break;
			case INFUSED:
				if (r.nextInt(100) == 0) {
					SparkleParticleData data = SparkleParticleData.sparkle(r.nextFloat() * 0.2F + 1F, 0F, 1F, 1F, 5);
					world.addParticle(data, pos.getX() + r.nextFloat(), pos.getY() + 1.05, pos.getZ() + r.nextFloat(), 0, 0, 0);
				}
				break;
			case MUTATED:
				if (r.nextInt(100) == 0) {
					SparkleParticleData data = r.nextInt(4) > 0
							? SparkleParticleData.sparkle(r.nextFloat() * 0.2F + 1F, 1F, 0F, 1F, 5)
							: SparkleParticleData.sparkle(r.nextFloat() * 0.2F + 1F, 1F, 1F, 0F, 5);
					world.addParticle(data, pos.getX() + r.nextFloat(), pos.getY() + 1.05, pos.getZ() + r.nextFloat(), 0, 0, 0);
				}
				break;
			default:
				break;
		}
	}

	/**
	 * Called (by the eat-block goal mixin) after a mob, usually a sheep, has eaten this block.
	 */
	public void onEatenBy(LivingEntity entity) {
		switch (variant) {
			case INFUSED:
				entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, INFUSED_EFFECT_DURATION, 0, true, true));
				break;
			case MUTATED:
				if (entity instanceof Sheep sheep && entity.getRandom().nextInt(5) == 0) {
					((LivingEntityAccessor) entity).botania_playHurtSound(entity.damageSources().generic());
					sheep.setSheared(true);
				}
				int numEffects = entity.getRandom().nextInt(3) + entity.getRandom().nextInt(3);
				if (numEffects == 1) {
					applyEffect(entity, RANDOM_EFFECTS.get(entity.getRandom().nextInt(RANDOM_EFFECTS.size())));
				} else if (numEffects > 1) {
					var randomEffects = new ArrayList<>(RANDOM_EFFECTS);
					Collections.shuffle(randomEffects);
					for (int i = 0; i < numEffects; i++) {
						applyEffect(entity, randomEffects.get(i));
					}
				}
				break;
			default:
				break;
		}
	}

	private static void applyEffect(LivingEntity entity, Holder<MobEffect> effect) {
		entity.addEffect(new MobEffectInstance(effect, EFFECT_DURATIONS.getInt(effect), 0,
				// make invis particles easier to see
				effect != MobEffects.INVISIBILITY, true));
	}
}

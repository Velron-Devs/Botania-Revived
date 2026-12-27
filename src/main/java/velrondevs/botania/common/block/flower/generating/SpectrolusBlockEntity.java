package velrondevs.botania.common.block.flower.generating;

import com.google.common.collect.Iterables;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import velrondevs.botania.api.block_entity.GeneratingFlowerBlockEntity;
import velrondevs.botania.api.block_entity.RadiusDescriptor;
import velrondevs.botania.client.core.helper.RenderHelper;
import velrondevs.botania.common.helper.ColorHelper;
import velrondevs.botania.common.helper.DelayHelper;
import velrondevs.botania.registry.BotaniaFlowerBlocks;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.function.Predicate;

public class SpectrolusBlockEntity extends GeneratingFlowerBlockEntity {
	public static final String TAG_NEXT_COLOR = "nextColor";
	/** Written by every flower placed after the seed-order upgrade. Flowers saved without it keep the legacy WHITE to BLACK order. */
	public static final String TAG_SEED_ORDER = "seedOrder";
	private static final int WOOL_GEN = 1200;
	private static final int SHEEP_GEN = 5000;
	private static final int BABY_SHEEP_GEN = 1;

	private static final int RANGE = 1;

	private DyeColor nextColor = DyeColor.WHITE;
	// A freshly constructed flower uses the seed order; loading NBT without TAG_SEED_ORDER (old flower) switches to legacy.
	private boolean seedOrder = true;
	private boolean colorInitialized = false;

	public SpectrolusBlockEntity(BlockPos pos, BlockState state) {
		super(BotaniaFlowerBlocks.SPECTROLUS, pos, state);
	}

	@Override
	public void tickFlower() {
		super.tickFlower();

		if (getLevel().isClientSide()) {
			return;
		}

		if (!colorInitialized) {
			colorInitialized = true;
			if (seedOrder && getLevel() instanceof ServerLevel serverLevel) {
				nextColor = seedSequence(serverLevel.getSeed()).get(0);
			}
			sync();
		}

		var sheeps = getLevel().getEntitiesOfClass(Sheep.class, new AABB(getEffectivePos()), Entity::isAlive);

		AABB itemAABB = new AABB(Vec3.atLowerCornerOf(getEffectivePos().offset(-RANGE, -RANGE, -RANGE)), Vec3.atLowerCornerOf(getEffectivePos().offset(RANGE + 1, RANGE + 1, RANGE + 1)));
		Predicate<ItemEntity> selector = e -> DelayHelper.canInteractWithImmediate(this, e);
		var items = getLevel().getEntitiesOfClass(ItemEntity.class, itemAABB, selector);

		for (Entity target : Iterables.concat(sheeps, items)) {
			if (target instanceof Sheep sheep) {
				if (!sheep.isSheared() && sheep.getColor() == nextColor) {
					addManaAndCycle(sheep.isBaby() ? BABY_SHEEP_GEN : SHEEP_GEN);
					float pitch = sheep.isBaby() ? (level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 0.2F + 1.5F : (level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 0.2F + 1.0F;

					sheep.playSound(SoundEvents.SHEEP_DEATH, 0.9F, pitch);
					sheep.playSound(SoundEvents.GENERIC_EAT.value(), 1, 1);

					ItemStack morbid = new ItemStack(sheep.isOnFire() ? Items.COOKED_MUTTON : Items.MUTTON);
					((ServerLevel) getLevel()).sendParticles(new ItemParticleOption(ParticleTypes.ITEM, morbid.getItem()), target.getX(), target.getY() + target.getEyeHeight(), target.getZ(), 20, 0.1D, 0.1D, 0.1D, 0.05D);

					ItemStack wool = new ItemStack(ColorHelper.WOOL_MAP.apply(sheep.getColor()));
					((ServerLevel) getLevel()).sendParticles(new ItemParticleOption(ParticleTypes.ITEM, wool.getItem()), target.getX(), target.getY() + target.getEyeHeight(), target.getZ(), 20, 0.1D, 0.1D, 0.1D, 0.05D);
				}
				sheep.setHealth(0);
			} else if (target instanceof ItemEntity item) {
				ItemStack stack = item.getItem();

				if (!stack.isEmpty() && ColorHelper.isWool(Block.byItem(stack.getItem()))) {
					Block expected = ColorHelper.WOOL_MAP.apply(nextColor);

					if (expected.asItem() == stack.getItem()) {
						addManaAndCycle(WOOL_GEN);
						((ServerLevel) getLevel()).sendParticles(new ItemParticleOption(ParticleTypes.ITEM, stack.getItem()), target.getX(), target.getY(), target.getZ(), 20, 0.1D, 0.1D, 0.1D, 0.05D);
					}

					target.discard();
				}
			}
		}
	}

	private void addManaAndCycle(int toAdd) {
		addMana(toAdd);
		nextColor = computeNext(nextColor);
		sync();
	}

	private DyeColor computeNext(DyeColor current) {
		if (seedOrder && getLevel() instanceof ServerLevel serverLevel) {
			List<DyeColor> order = seedSequence(serverLevel.getSeed());
			return order.get((order.indexOf(current) + 1) % order.size());
		}
		return current == DyeColor.BLACK ? DyeColor.WHITE : DyeColor.byId(current.getId() + 1);
	}

	/** Deterministic shuffled order of the 16 dye colours derived from the world seed. */
	public static List<DyeColor> seedSequence(long worldSeed) {
		List<DyeColor> order = new ArrayList<>(List.of(DyeColor.values()));
		Collections.shuffle(order, new Random(worldSeed));
		return order;
	}

	@Override
	public RadiusDescriptor getRadius() {
		return RadiusDescriptor.Rectangle.square(getEffectivePos(), RANGE);
	}

	public DyeColor getNextColor() {
		return nextColor;
	}

	@Override
	public int getMaxMana() {
		return 16000;
	}

	@Override
	public int getColor() {
		return ColorHelper.getColorLegibleOnGrayBackground(nextColor);
	}

	public static class WandHud extends BindableFlowerWandHud<SpectrolusBlockEntity> {
		public WandHud(SpectrolusBlockEntity flower) {
			super(flower);
		}

		@Override
		public void renderHUD(GuiGraphicsExtractor gui, Minecraft mc) {
			ItemStack stack = new ItemStack(ColorHelper.WOOL_MAP.apply(flower.nextColor));

			if (stack.isEmpty()) {
				super.renderHUD(gui, mc);
			} else {
				int halfWidth = RenderHelper.itemWithNameWidth(mc, stack) / 2;
				int centerY = mc.getWindow().getGuiScaledHeight() / 2;

				super.renderHUD(gui, mc, halfWidth + 2, halfWidth + 2, 48);
				RenderHelper.renderItemWithNameCentered(gui, mc, stack, centerY + 30, ColorHelper.getColorLegibleOnGrayBackground(flower.nextColor));
			}
		}
	}

	@Override
	public void writeToPacketNBT(CompoundTag cmp, HolderLookup.Provider registries) {
		super.writeToPacketNBT(cmp, registries);
		cmp.putBoolean(TAG_SEED_ORDER, seedOrder);
		if (colorInitialized) {
			cmp.putInt(TAG_NEXT_COLOR, nextColor.ordinal());
		}
	}

	@Override
	public void readFromPacketNBT(CompoundTag cmp, HolderLookup.Provider registries) {
		super.readFromPacketNBT(cmp, registries);
		// Missing flag means the flower was saved before the seed order existed: keep the legacy order.
		seedOrder = cmp.contains(TAG_SEED_ORDER) && cmp.getBooleanOr(TAG_SEED_ORDER, false);
		if (cmp.contains(TAG_NEXT_COLOR)) {
			nextColor = DyeColor.byId(cmp.getIntOr(TAG_NEXT_COLOR, 0));
			colorInitialized = true;
		}
	}

	@Override
	protected String[] itemDataKeys() {
		return new String[] { TAG_NEXT_COLOR, TAG_SEED_ORDER };
	}
}

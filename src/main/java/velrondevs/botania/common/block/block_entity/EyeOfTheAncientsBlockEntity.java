package velrondevs.botania.common.block.block_entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.NotNull;

import velrondevs.botania.registry.BotaniaBlockEntities;

import java.util.function.Predicate;

public class EyeOfTheAncientsBlockEntity extends BotaniaBlockEntity {
	private static final String TAG_MODE = "animalMode";

	public int entities = 0;
	private AnimalMode mode = AnimalMode.ALL;

	public EyeOfTheAncientsBlockEntity(BlockPos pos, BlockState state) {
		super(BotaniaBlockEntities.FOREST_EYE, pos, state);
	}

	public AnimalMode getMode() {
		return mode;
	}

	public AnimalMode cycleMode() {
		mode = mode.next();
		setChanged();
		return mode;
	}

	public static void serverTick(Level level, BlockPos worldPosition, BlockState state, EyeOfTheAncientsBlockEntity self) {
		int range = 6;
		AABB area = new AABB(Vec3.atLowerCornerOf(worldPosition.offset(-range, -range, -range)), Vec3.atLowerCornerOf(worldPosition.offset(range + 1, range + 1, range + 1)));
		int entityCount = level.getEntitiesOfClass(Animal.class, area, self.mode).size();
		if (entityCount != self.entities) {
			self.entities = entityCount;
			level.updateNeighbourForOutputSignal(worldPosition, state.getBlock());
		}
	}

	@Override
	public void writePacketNBT(CompoundTag cmp, HolderLookup.Provider registries) {
		cmp.putString(TAG_MODE, mode.getSerializedName());
	}

	@Override
	public void readPacketNBT(CompoundTag cmp, HolderLookup.Provider registries) {
		mode = AnimalMode.byName(cmp.getStringOr(TAG_MODE, ""));
	}

	/**
	 * Which animals the Eye of the Ancients counts. Cycled by right-clicking the block.
	 */
	public enum AnimalMode implements StringRepresentable, Predicate<Animal> {
		ALL("all_animals", animal -> animal.isAlive()),
		ADULTS("adult_animals", animal -> animal.isAlive() && !animal.isBaby()),
		BABIES("baby_animals", animal -> animal.isAlive() && animal.isBaby());

		private final String name;
		private final Predicate<Animal> predicate;

		AnimalMode(String name, Predicate<Animal> predicate) {
			this.name = name;
			this.predicate = predicate;
		}

		@Override
		public boolean test(Animal animal) {
			return predicate.test(animal);
		}

		@NotNull
		@Override
		public String getSerializedName() {
			return name;
		}

		public AnimalMode next() {
			AnimalMode[] values = values();
			return values[(ordinal() + 1) % values.length];
		}

		public static AnimalMode byName(String name) {
			for (AnimalMode m : values()) {
				if (m.name.equals(name)) {
					return m;
				}
			}
			return ALL;
		}
	}

}

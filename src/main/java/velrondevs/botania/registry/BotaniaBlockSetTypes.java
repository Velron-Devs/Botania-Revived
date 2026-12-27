package velrondevs.botania.registry;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;

import velrondevs.botania.xplat.XplatAbstractions;

public class BotaniaBlockSetTypes {
	public static final BlockSetType LIVINGWOOD_BLOCK_SET = XplatAbstractions.INSTANCE.registerWoodBlockSetType("livingwood");
	public static final BlockSetType DREAMWOOD_BLOCK_SET = XplatAbstractions.INSTANCE.registerWoodBlockSetType("dreamwood");
	public static final BlockSetType SHIMMERWOOD_BLOCK_SET = XplatAbstractions.INSTANCE.registerWoodBlockSetType("shimmerwood");

	public static final BlockSetType LIVINGROCK_BLOCK_SET = registerStoneBlockSetType("livingrock");
	public static final BlockSetType SHIMMERROCK_BLOCK_SET = registerStoneBlockSetType("shimmerrock");
	public static final BlockSetType CORPOREA_BLOCK_SET = registerStoneBlockSetType("corporea");

	public static final BlockSetType METAMORPHIC_FOREST_BLOCK_SET = registerStoneBlockSetType("metamorphic_forest");
	public static final BlockSetType METAMORPHIC_PLAINS_BLOCK_SET = registerStoneBlockSetType("metamorphic_plains");
	public static final BlockSetType METAMORPHIC_MOUNTAIN_BLOCK_SET = registerStoneBlockSetType("metamorphic_mountain");
	public static final BlockSetType METAMORPHIC_FUNGAL_BLOCK_SET = registerStoneBlockSetType("metamorphic_fungal");
	public static final BlockSetType METAMORPHIC_SWAMP_BLOCK_SET = registerStoneBlockSetType("metamorphic_swamp");
	public static final BlockSetType METAMORPHIC_DESERT_BLOCK_SET = registerStoneBlockSetType("metamorphic_desert");
	public static final BlockSetType METAMORPHIC_TAIGA_BLOCK_SET = registerStoneBlockSetType("metamorphic_taiga");
	public static final BlockSetType METAMORPHIC_MESA_BLOCK_SET = registerStoneBlockSetType("metamorphic_mesa");

	public static final WoodType LIVINGWOOD = XplatAbstractions.INSTANCE.registerWoodType("livingwood", LIVINGWOOD_BLOCK_SET);
	public static final WoodType DREAMWOOD = XplatAbstractions.INSTANCE.registerWoodType("dreamwood", DREAMWOOD_BLOCK_SET);
	public static final WoodType SHIMMERWOOD = XplatAbstractions.INSTANCE.registerWoodType("shimmerwood", SHIMMERWOOD_BLOCK_SET);

	// Same behaviour as the vanilla stone set: pressure plates only react to mobs and buttons ignore arrows
	private static BlockSetType registerStoneBlockSetType(String name) {
		return BlockSetType.register(new BlockSetType("botania:" + name, true, true, false,
				BlockSetType.PressurePlateSensitivity.MOBS, SoundType.STONE,
				SoundEvents.IRON_DOOR_CLOSE, SoundEvents.IRON_DOOR_OPEN,
				SoundEvents.IRON_TRAPDOOR_CLOSE, SoundEvents.IRON_TRAPDOOR_OPEN,
				SoundEvents.STONE_PRESSURE_PLATE_CLICK_OFF, SoundEvents.STONE_PRESSURE_PLATE_CLICK_ON,
				SoundEvents.STONE_BUTTON_CLICK_OFF, SoundEvents.STONE_BUTTON_CLICK_ON));
	}
}

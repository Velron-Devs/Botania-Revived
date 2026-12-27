package velrondevs.botania.datagen.util;

import net.minecraft.world.level.block.Block;

import velrondevs.botania.registry.BotaniaBlocks;

import java.util.List;

/**
 * Stone buttons and stone pressure plates of the Botania stone blocks, together with the block that gives them
 * their texture. Shared by the blockstate, item model, tag and recipe providers.
 */
public final class StoneFittings {
	public record Entry(Block base, Block button, Block pressurePlate) {}

	public static final List<Entry> ALL = List.of(
			new Entry(BotaniaBlocks.livingrock, BotaniaBlocks.livingrockButton, BotaniaBlocks.livingrockPressurePlate),
			new Entry(BotaniaBlocks.shimmerrock, BotaniaBlocks.shimmerrockButton, BotaniaBlocks.shimmerrockPressurePlate),
			new Entry(BotaniaBlocks.corporeaBlock, BotaniaBlocks.corporeaButton, BotaniaBlocks.corporeaPressurePlate),
			new Entry(BotaniaBlocks.biomeStoneForest, BotaniaBlocks.biomeStoneForestButton, BotaniaBlocks.biomeStoneForestPressurePlate),
			new Entry(BotaniaBlocks.biomeStonePlains, BotaniaBlocks.biomeStonePlainsButton, BotaniaBlocks.biomeStonePlainsPressurePlate),
			new Entry(BotaniaBlocks.biomeStoneMountain, BotaniaBlocks.biomeStoneMountainButton, BotaniaBlocks.biomeStoneMountainPressurePlate),
			new Entry(BotaniaBlocks.biomeStoneFungal, BotaniaBlocks.biomeStoneFungalButton, BotaniaBlocks.biomeStoneFungalPressurePlate),
			new Entry(BotaniaBlocks.biomeStoneSwamp, BotaniaBlocks.biomeStoneSwampButton, BotaniaBlocks.biomeStoneSwampPressurePlate),
			new Entry(BotaniaBlocks.biomeStoneDesert, BotaniaBlocks.biomeStoneDesertButton, BotaniaBlocks.biomeStoneDesertPressurePlate),
			new Entry(BotaniaBlocks.biomeStoneTaiga, BotaniaBlocks.biomeStoneTaigaButton, BotaniaBlocks.biomeStoneTaigaPressurePlate),
			new Entry(BotaniaBlocks.biomeStoneMesa, BotaniaBlocks.biomeStoneMesaButton, BotaniaBlocks.biomeStoneMesaPressurePlate)
	);

	private StoneFittings() {}
}

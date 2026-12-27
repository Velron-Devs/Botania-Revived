package velrondevs.botania.datagen.providers.recipes;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.Tags;

import velrondevs.botania.common.crafting.RunicAltarRecipe;
import velrondevs.botania.common.crafting.recipe.HeadRecipe;
import velrondevs.botania.common.lib.BotaniaTags;
import velrondevs.botania.registry.BotaniaBlocks;
import velrondevs.botania.registry.BotaniaFlowerBlocks;
import velrondevs.botania.registry.BotaniaItems;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import static velrondevs.botania.common.lib.ResourceLocationHelper.prefix;

public class RunicAltarProvider extends BotaniaRecipeProvider {
	public RunicAltarProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> registries) {
		super(packOutput, registries);
	}

	@Override
	public String getName() {
		return "Botania runic altar recipes";
	}

	@Override
	protected void buildRecipes(RecipeOutput consumer) {
		final int costTier1 = 5200;
		final int costTier2 = 8000;
		final int costTier3 = 12000;
		final int costWitherManaRose = 20000;

		Ingredient manaSteel = Ingredient.of(BotaniaTags.Items.INGOTS_MANASTEEL);
		Ingredient manaDiamond = Ingredient.of(BotaniaTags.Items.GEMS_MANA_DIAMOND);
		Ingredient manaPowder = Ingredient.of(BotaniaTags.Items.DUSTS_MANA);
		Ingredient manaQuartz = Ingredient.of(BotaniaItems.manaQuartz);
		rune(consumer, idFor("water"), new ItemStack(BotaniaItems.runeWater, 2), costTier1, manaPowder, manaSteel, Ingredient.of(Items.BONE_MEAL), Ingredient.of(Blocks.SUGAR_CANE), Ingredient.of(Tags.Items.TOOLS_FISHING_ROD));
		rune(consumer, idFor("fire"), new ItemStack(BotaniaItems.runeFire, 2), costTier1, manaPowder, manaSteel, Ingredient.of(Items.NETHER_BRICK), Ingredient.of(Items.GUNPOWDER), Ingredient.of(Items.COAL, Items.CHARCOAL));

		Ingredient stone = Ingredient.of(Blocks.STONE);
		Ingredient mud = Ingredient.of(Blocks.MUD);
		rune(consumer, idFor("earth"), new ItemStack(BotaniaItems.runeEarth, 2), costTier1, manaPowder, manaSteel, stone, mud, Ingredient.of(Blocks.BROWN_MUSHROOM, Blocks.RED_MUSHROOM));

		rune(consumer, idFor("air"), new ItemStack(BotaniaItems.runeAir, 2), costTier1, manaPowder, manaSteel, Ingredient.of(ItemTags.WOOL_CARPETS), Ingredient.of(Items.FEATHER), Ingredient.of(Items.STRING));

		Ingredient fire = Ingredient.of(BotaniaItems.runeFire);
		Ingredient water = Ingredient.of(BotaniaItems.runeWater);
		Ingredient earth = Ingredient.of(BotaniaItems.runeEarth);
		Ingredient air = Ingredient.of(BotaniaItems.runeAir);

		Ingredient sapling = Ingredient.of(ItemTags.SAPLINGS);
		Ingredient leaves = Ingredient.of(ItemTags.LEAVES);
		Ingredient sand = Ingredient.of(ItemTags.SAND);
		rune(consumer, idFor("spring"), new ItemStack(BotaniaItems.runeSpring), costTier2, List.of(water, fire), sapling, sapling, sapling, Ingredient.of(Items.WHEAT));
		rune(consumer, idFor("summer"), new ItemStack(BotaniaItems.runeSummer), costTier2, List.of(earth, air), sand, sand, Ingredient.of(Items.SLIME_BALL), Ingredient.of(Items.MELON_SLICE));
		rune(consumer, idFor("autumn"), new ItemStack(BotaniaItems.runeAutumn), costTier2, List.of(fire, air), leaves, leaves, leaves, Ingredient.of(Items.SPIDER_EYE));

		rune(consumer, idFor("winter"), new ItemStack(BotaniaItems.runeWinter), costTier2, List.of(water, earth), Ingredient.of(Blocks.SNOW_BLOCK), Ingredient.of(Blocks.SNOW_BLOCK), Ingredient.of(ItemTags.WOOL), Ingredient.of(Blocks.CAKE));

		Ingredient spring = Ingredient.of(BotaniaItems.runeSpring);
		Ingredient summer = Ingredient.of(BotaniaItems.runeSummer);
		Ingredient autumn = Ingredient.of(BotaniaItems.runeAutumn);
		Ingredient winter = Ingredient.of(BotaniaItems.runeWinter);

		rune(consumer, idFor("mana"), new ItemStack(BotaniaItems.runeMana), costTier2, manaSteel, manaSteel, manaSteel, manaSteel, manaSteel, Ingredient.of(BotaniaItems.manaPearl));

		rune(consumer, idFor("lust"), new ItemStack(BotaniaItems.runeLust), costTier3, List.of(summer, air), manaDiamond, manaDiamond, manaQuartz);
		rune(consumer, idFor("gluttony"), new ItemStack(BotaniaItems.runeGluttony), costTier3, List.of(winter, fire), manaDiamond, manaDiamond, manaQuartz);
		rune(consumer, idFor("greed"), new ItemStack(BotaniaItems.runeGreed), costTier3, List.of(spring, water), manaDiamond, manaDiamond, manaQuartz);
		rune(consumer, idFor("sloth"), new ItemStack(BotaniaItems.runeSloth), costTier3, List.of(autumn, air), manaDiamond, manaDiamond, manaQuartz);
		rune(consumer, idFor("wrath"), new ItemStack(BotaniaItems.runeWrath), costTier3, List.of(winter, earth), manaDiamond, manaDiamond, manaQuartz);
		rune(consumer, idFor("envy"), new ItemStack(BotaniaItems.runeEnvy), costTier3, List.of(winter, water), manaDiamond, manaDiamond, manaQuartz);
		rune(consumer, idFor("light"), new ItemStack(BotaniaItems.runeLight), costTier2, List.of(Ingredient.of(BotaniaItems.runeMana)), Ingredient.of(Items.GLOWSTONE_DUST), Ingredient.of(Items.GLOWSTONE_DUST), manaSteel);
		rune(consumer, idFor("shadow"), new ItemStack(BotaniaItems.runeShadow), costTier2, List.of(Ingredient.of(BotaniaItems.runeMana)), Ingredient.of(Items.INK_SAC), Ingredient.of(Items.INK_SAC), manaSteel);
		rune(consumer, idFor("storm"), new ItemStack(BotaniaItems.runeStorm), costTier3, List.of(air, water), Ingredient.of(Items.LIGHTNING_ROD), Ingredient.of(BotaniaItems.manaPearl));
		rune(consumer, idFor("pride"), new ItemStack(BotaniaItems.runePride), costTier3, List.of(summer, fire), manaDiamond, manaDiamond, manaQuartz);

		rune(consumer, idFor("deception"), new ItemStack(BotaniaItems.runeDeception), 20000, List.of(spring, water), Ingredient.of(BotaniaItems.pixieDust), Ingredient.of(BotaniaItems.dreamwoodTwig), Ingredient.of(BotaniaBlocks.manaDiamondBlock));

		head(consumer, idFor("head"), new ItemStack(Items.PLAYER_HEAD), 22500, Ingredient.of(Items.SKELETON_SKULL), Ingredient.of(BotaniaItems.pixieDust), Ingredient.of(Items.PRISMARINE_CRYSTALS), Ingredient.of(Items.NAME_TAG, Items.WRITTEN_BOOK), Ingredient.of(Items.GOLDEN_APPLE));
		rune(consumer, idFor("wither_mana_rose"), new ItemStack(BotaniaFlowerBlocks.witherManaRose), costWitherManaRose,
				List.of(Ingredient.of(BotaniaItems.runePride), Ingredient.of(BotaniaItems.runeDeception), fire, water),
				Ingredient.of(BotaniaItems.unactivatedWitherManaRose),
				manaDiamond,
				Ingredient.of(BotaniaItems.manaPearl),
				manaPowder,
				Ingredient.of(BotaniaFlowerBlocks.loonium),
				Ingredient.of(BotaniaBlocks.motifDaybloom));
	}

	private static ResourceLocation idFor(String s) {
		return prefix("runic_altar/" + s);
	}

	protected static void rune(RecipeOutput consumer, ResourceLocation id, ItemStack output, int mana, Ingredient... inputs) {
		consumer.accept(id, new RunicAltarRecipe(output, mana, inputs), null);
	}

	/**
	 * Runic altar recipe with catalysts: ingredients that have to be in the altar but are returned unchanged.
	 */
	protected static void rune(RecipeOutput consumer, ResourceLocation id, ItemStack output, int mana, List<Ingredient> catalysts, Ingredient... inputs) {
		consumer.accept(id, new RunicAltarRecipe(output, mana, inputs).setCatalysts(catalysts), null);
	}

	private static void head(RecipeOutput consumer, ResourceLocation id, ItemStack output, int mana, Ingredient... inputs) {
		consumer.accept(id, new HeadRecipe(output, mana, inputs), null);
	}
}

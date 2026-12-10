package velrondevs.botania.datagen.providers.botaniaextras;

import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.criterion.InventoryChangeTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.SpecialRecipeBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;

import velrondevs.botania.common.lib.BotaniaTags;
import velrondevs.botania.datagen.providers.recipes.BotaniaRecipeProvider;
import velrondevs.botania.module.botaniaextras.BotaniaExtrasModule;
import velrondevs.botania.module.botaniaextras.BotaniaExtrasUtilities;
import velrondevs.botania.module.botaniaextras.BotaniaExtrasWoods;
import velrondevs.botania.module.botaniaextras.crafting.ColorizerDyeRecipe;
import velrondevs.botania.module.botaniaextras.item.CoatOfArmsItem;
import velrondevs.botania.registry.BotaniaItems;

import java.util.concurrent.CompletableFuture;

import static velrondevs.botania.common.lib.ResourceLocationHelper.prefix;

public class BotaniaExtrasUtilityRecipeProvider extends BotaniaRecipeProvider {
	private static final String DIR = BotaniaExtrasModule.ID + "/";

	public BotaniaExtrasUtilityRecipeProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> registries) {
		super(packOutput, registries);
	}

	@Override
	public String getName() {
		return "Botania Extras utility recipes";
	}

	private static Identifier id(String path) {
		return prefix(DIR + path);
	}

	private static String name(ItemLike item) {
		return BuiltInRegistries.ITEM.getKey(item.asItem()).getPath();
	}

	private static Criterion<InventoryChangeTrigger.TriggerInstance> has(ItemLike item) {
		return InventoryChangeTrigger.TriggerInstance.hasItems(item);
	}

	@Override
	protected void buildRecipes(RecipeOutput unconditional) {
		RecipeOutput output = unconditional.withConditions(BotaniaExtrasModule.INSTANCE.enabledCondition());

		ShapedRecipeBuilder.shaped(items(), RecipeCategory.REDSTONE, BotaniaExtrasUtilities.livingwoodFunnel)
				.define('L', BotaniaTags.Items.LIVINGWOOD_LOGS)
				.define('C', Blocks.CHEST)
				.pattern("L L")
				.pattern("LCL")
				.pattern(" L ")
				.unlockedBy("has_item", has(Blocks.CHEST))
				.save(output, key(id(name(BotaniaExtrasUtilities.livingwoodFunnel))));

		ShapedRecipeBuilder.shaped(items(), RecipeCategory.TOOLS, BotaniaExtrasUtilities.toolbelt)
				.define('C', Blocks.CHEST)
				.define('L', Items.LEATHER)
				.define('P', BotaniaItems.pixieDust)
				.define('S', BotaniaItems.runeSloth)
				.pattern("CL ")
				.pattern("L L")
				.pattern("PLS")
				.unlockedBy("has_item", has(BotaniaItems.pixieDust))
				.save(output, key(id(name(BotaniaExtrasUtilities.toolbelt))));

		ShapedRecipeBuilder.shaped(items(), RecipeCategory.TOOLS, BotaniaExtrasUtilities.clericalColorizer)
				.define('P', BotaniaItems.lensPaint)
				.define('E', BotaniaTags.Items.INGOTS_ELEMENTIUM)
				.pattern("PE ")
				.pattern("E E")
				.pattern(" E ")
				.unlockedBy("has_item", has(BotaniaItems.lensPaint))
				.save(output, key(id(name(BotaniaExtrasUtilities.clericalColorizer))));
		SpecialRecipeBuilder.special(ColorizerDyeRecipe::new).save(output, id("dynamic/clerical_colorizer_dye").toString());

		for (int i = 0; i <= CoatOfArmsItem.FABULOUS; i++) {
			ItemLike leaves = BotaniaExtrasWoods.sets().get(i).leaves();
			ItemLike coat = BotaniaExtrasUtilities.coats().get(i);
			ShapedRecipeBuilder.shaped(items(), RecipeCategory.MISC, coat)
					.define('L', leaves)
					.define('S', BotaniaItems.manaString)
					.pattern("LLL")
					.pattern("LSL")
					.pattern("LLL")
					.group("botania:coat_of_arms")
					.unlockedBy("has_item", has(leaves))
					.save(output, key(id(name(coat))));
		}
		flagCoats(output);
	}

	// Eight iridescent leaves in the colours of the flag: top row, both sides, bottom row
	private void flagCoats(RecipeOutput output) {
		flagCoat(output, "argentinian", "LLLWWLLL");
		flagCoat(output, "bolivian", "RRRYYGGG");
		flagCoat(output, "brazilian", "GYGBYGYG");
		flagCoat(output, "colombian", "YYYBBRRR");
		flagCoat(output, "costa_rican", "BWBRRBWB");
		flagCoat(output, "cuban", "RBBRWRBB");
		flagCoat(output, "dominican", "BWRWWRWB");
		flagCoat(output, "ecuadorian", "YMYBBRRR");
		flagCoat(output, "salvadoran", "BBBWIBBB");
		flagCoat(output, "guatemalan", "LWLLLLWL");
		flagCoat(output, "honduran", "CCCWWCCC");
		flagCoat(output, "mexican", "GWRGRGWR");
		flagCoat(output, "nicaraguan", "BBBWYBBB");
		flagCoat(output, "panamanian", "WWRWRBBW");
		flagCoat(output, "paraguayan", "RRRWWBBB");
		flagCoat(output, "peruvian", "RWRRRRWR");
		flagCoat(output, "puerto_rican", "RRRLWRRR");
		flagCoat(output, "uruguayan", "YWWBBWWW");
		flagCoat(output, "venezuelan", "YYYBWRRR");
		flagCoat(output, "haitian", "BWBBBRRR");
		flagCoat(output, "equatorial_guinean", "BGGBWBRR");
	}

	private void flagCoat(RecipeOutput output, String country, String flag) {
		ItemLike coat = BotaniaExtrasUtilities.coats().get(CoatOfArmsItem.NAMES.indexOf(country));
		ShapedRecipeBuilder builder = ShapedRecipeBuilder.shaped(items(), RecipeCategory.MISC, coat)
				.define('S', BotaniaItems.manaString)
				.pattern(flag.substring(0, 3))
				.pattern(flag.charAt(3) + "S" + flag.charAt(4))
				.pattern(flag.substring(5))
				.group("botania:coat_of_arms")
				.unlockedBy("has_item", has(BotaniaItems.manaString));
		flag.chars().distinct().forEach(key -> builder.define((char) key, flagLeaves((char) key)));
		builder.save(output, key(id(name(coat))));
	}

	private static ItemLike flagLeaves(char key) {
		DyeColor color = switch (key) {
			case 'W' -> DyeColor.WHITE;
			case 'L' -> DyeColor.LIGHT_BLUE;
			case 'Y' -> DyeColor.YELLOW;
			case 'I' -> DyeColor.LIME;
			case 'C' -> DyeColor.CYAN;
			case 'B' -> DyeColor.BLUE;
			case 'M' -> DyeColor.BROWN;
			case 'G' -> DyeColor.GREEN;
			case 'R' -> DyeColor.RED;
			default -> throw new IllegalArgumentException("Unknown flag colour: " + key);
		};
		return BotaniaExtrasWoods.sets().get(color.ordinal()).leaves();
	}
}

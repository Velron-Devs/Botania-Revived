package velrondevs.botania.datagen.providers.recipes;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.StonecutterRecipe;
import net.minecraft.world.level.ItemLike;

import org.jetbrains.annotations.NotNull;

import velrondevs.botania.common.lib.ResourceLocationHelper;
import velrondevs.botania.datagen.util.StoneFittings;
import velrondevs.botania.registry.BotaniaBlocks;

import java.util.concurrent.CompletableFuture;

/**
 * Recipes for the block variants added on top of the base set: stone buttons, stone pressure plates and the
 * walls for corporea and shimmerrock. They follow the vanilla stone recipes.
 */
public class VariantRecipeProvider extends BotaniaRecipeProvider {
	public VariantRecipeProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> registries) {
		super(packOutput, registries);
	}

	@Override
	protected void buildRecipes(RecipeOutput consumer) {
		for (StoneFittings.Entry fitting : StoneFittings.ALL) {
			button(consumer, fitting.button(), fitting.base());
			pressurePlate(consumer, fitting.pressurePlate(), fitting.base());
		}

		wall(consumer, BotaniaBlocks.shimmerrockWall, BotaniaBlocks.shimmerrock);
		wall(consumer, BotaniaBlocks.corporeaWall, BotaniaBlocks.corporeaBlock);
	}

	private void button(RecipeOutput consumer, ItemLike button, ItemLike base) {
		ShapelessRecipeBuilder.shapeless(items(), RecipeCategory.REDSTONE, button)
				.requires(base)
				.unlockedBy("has_item", conditionsFromItem(base))
				.save(consumer);
		stonecutting(consumer, base, button);
	}

	private void pressurePlate(RecipeOutput consumer, ItemLike plate, ItemLike base) {
		ShapedRecipeBuilder.shaped(items(), RecipeCategory.REDSTONE, plate)
				.define('#', base)
				.pattern("##")
				.unlockedBy("has_item", conditionsFromItem(base))
				.save(consumer);
		stonecutting(consumer, base, plate);
	}

	private void wall(RecipeOutput consumer, ItemLike wall, ItemLike base) {
		ShapedRecipeBuilder.shaped(items(), RecipeCategory.MISC, wall, 6)
				.define('B', base)
				.pattern("BBB")
				.pattern("BBB")
				.unlockedBy("has_item", conditionsFromItem(base))
				.save(consumer);
		stonecutting(consumer, base, wall);
	}

	private void stonecutting(RecipeOutput consumer, ItemLike input, ItemLike output) {
		Identifier inputId = BuiltInRegistries.ITEM.getKey(input.asItem());
		Identifier outputId = BuiltInRegistries.ITEM.getKey(output.asItem());
		consumer.accept(key(ResourceLocationHelper.prefix("stonecutting/" + inputId.getPath() + "_to_" + outputId.getPath())),
				new StonecutterRecipe(new Recipe.CommonInfo(true), Ingredient.of(input), new ItemStackTemplate(output.asItem())), null);
	}

	@NotNull
	@Override
	public String getName() {
		return "Botania variant recipes";
	}
}

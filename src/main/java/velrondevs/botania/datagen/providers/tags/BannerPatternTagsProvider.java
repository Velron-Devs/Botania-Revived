package velrondevs.botania.datagen.providers.tags;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.KeyTagProvider;
import net.minecraft.world.level.block.entity.BannerPattern;

import velrondevs.botania.common.lib.LibMisc;
import velrondevs.botania.common.lib.BotaniaTags;

import java.util.concurrent.CompletableFuture;

import static velrondevs.botania.registry.BotaniaBannerPatterns.*;

public class BannerPatternTagsProvider extends KeyTagProvider<BannerPattern> {
	public BannerPatternTagsProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider) {
		super(packOutput, Registries.BANNER_PATTERN, lookupProvider, LibMisc.MOD_ID);
	}

	@Override
	protected void addTags(HolderLookup.Provider provider) {
		// each tag is the set of patterns offered by one dedicated banner pattern item (see BotaniaItems)
		this.tag(BotaniaTags.BannerPatterns.PATTERN_ITEM_BOTANIA).add(LEXICON, LOGO, TINY_POTATO);
		this.tag(BotaniaTags.BannerPatterns.PATTERN_ITEM_MATERIALS).add(FISH, FLOWER, SAPLING);
		this.tag(BotaniaTags.BannerPatterns.PATTERN_ITEM_SPARK_AUGMENTS).add(SPARK_DISPERSIVE, SPARK_DOMINANT, SPARK_RECESSIVE, SPARK_ISOLATED);
		this.tag(BotaniaTags.BannerPatterns.PATTERN_ITEM_TOOLS).add(AXE, HOE, PICKAXE, SHOVEL, SWORD);
	}
}

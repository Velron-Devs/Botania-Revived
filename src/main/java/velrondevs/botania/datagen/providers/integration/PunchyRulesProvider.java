package velrondevs.botania.datagen.providers.integration;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;

import velrondevs.botania.common.lib.LibMisc;

import java.util.Map;

/**
 * Punchy (first-person animations) rules. Botania stores mana in minecraft:custom_data, so every mana change made
 * Punchy restart the equip animation of the held item. This rule makes it ignore those components for Botania items.
 * Nothing reads the file when Punchy is not installed.
 */
public class PunchyRulesProvider extends JsonFileProvider {
	public PunchyRulesProvider(PackOutput output) {
		super(output, PackOutput.Target.RESOURCE_PACK, "punchy_rules", "Botania Punchy rules");
	}

	@Override
	protected void addFiles(Map<ResourceLocation, JsonObject> files) {
		JsonArray items = new JsonArray();
		items.add(LibMisc.MOD_ID + ":*");
		JsonArray ignoredComponents = new JsonArray();
		ignoredComponents.add("minecraft:custom_data");
		ignoredComponents.add("minecraft:rarity");
		JsonObject equip = new JsonObject();
		equip.add("items", items);
		equip.add("ignore_components", ignoredComponents);
		JsonObject rule = new JsonObject();
		rule.add("equip", equip);
		JsonArray rules = new JsonArray();
		rules.add(rule);
		JsonObject root = new JsonObject();
		root.add("rules", rules);
		files.put(ResourceLocation.fromNamespaceAndPath(LibMisc.MOD_ID, "botania"), root);
	}
}

package velrondevs.botania.datagen.providers.lang;

import com.google.common.hash.Hashing;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

/**
 * Writes a language file in the order in which its entries are added, with a blank line wherever {@link #gap()} is
 * called. NeoForge's LanguageProvider and {@code DataProvider.saveStable} both sort the keys alphabetically.
 */
public abstract class OrderedLanguageProvider implements DataProvider {
	private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();

	private final PackOutput output;
	private final String modid;
	private final String locale;
	private final Map<String, String> entries = new LinkedHashMap<>();
	private final Set<String> afterGap = new HashSet<>();
	private boolean gap;

	protected OrderedLanguageProvider(PackOutput output, String modid, String locale) {
		this.output = output;
		this.modid = modid;
		this.locale = locale;
	}

	protected abstract void addTranslations();

	protected final void add(String key, String value) {
		if (entries.put(key, value) != null) {
			throw new IllegalStateException("Duplicate language key " + key + " in " + locale);
		}
		if (gap) {
			afterGap.add(key);
			gap = false;
		}
	}

	/** Changes the text of an entry that was already added, which stays in its place. */
	protected final void replace(String key, String value) {
		if (entries.replace(key, value) == null) {
			throw new IllegalStateException("No language key " + key + " to replace in " + locale);
		}
	}

	/** Leaves a blank line before the next entry. */
	protected final void gap() {
		gap = !entries.isEmpty();
	}

	@Override
	@SuppressWarnings("deprecation")
	public CompletableFuture<?> run(CachedOutput cache) {
		entries.clear();
		afterGap.clear();
		gap = false;
		addTranslations();
		Path path = output.getOutputFolder(PackOutput.Target.RESOURCE_PACK).resolve(modid).resolve("lang").resolve(locale + ".json");
		byte[] json = toJson().getBytes(StandardCharsets.UTF_8);
		return CompletableFuture.runAsync(() -> {
			try {
				cache.writeIfNeeded(path, json, Hashing.sha1().hashBytes(json));
			} catch (IOException e) {
				throw new UncheckedIOException(e);
			}
		});
	}

	private String toJson() {
		StringBuilder json = new StringBuilder("{");
		String separator = "\n";
		for (Map.Entry<String, String> entry : entries.entrySet()) {
			json.append(separator);
			if (afterGap.contains(entry.getKey())) {
				json.append('\n');
			}
			json.append("  ").append(GSON.toJson(entry.getKey())).append(": ").append(GSON.toJson(entry.getValue()));
			separator = ",\n";
		}
		return json.append("\n}\n").toString();
	}

	@Override
	public String getName() {
		return "Botania Languages (" + locale + ")";
	}
}

package velrondevs.botania.config;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.UnmodifiableConfig;
import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.electronwill.nightconfig.toml.TomlFormat;

import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.data.loading.DatagenModLoader;

import velrondevs.botania.api.BotaniaAPI;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.UnaryOperator;

/**
 * Moves values from the old config files to the current layout in config/botania/.
 * <p>
 * Old layout: botania-common.toml (everything common) and botania-client.toml.
 * New layout: modules-toggle.toml, common-toggle.toml, botania-server.toml, General-config.toml,
 * backpacks-stats.toml and chests-stats.toml.
 * <p>
 * It is path based: for every option defined by a new spec it looks for the same path (or a mapped old path)
 * in the old file and copies the value if it is valid. It must run before NeoForge loads the new files.
 * To migrate another file, add a {@link Target} to {@link #targets()}. Old files are never deleted or changed,
 * only copied once to *.pre-migration.bak.
 */
public final class BotaniaConfigMigration {
	private static final String LEGACY_COMMON = "botania-common.toml";
	private static final String LEGACY_CLIENT = "botania-client.toml";
	private static final String BACKUP_SUFFIX = ".pre-migration.bak";

	private static boolean done;

	private BotaniaConfigMigration() {}

	/**
	 * One new file: where it comes from, which spec describes it and how a path of the new file maps to a path of the old one.
	 */
	private record Target(String legacyFile, String newFile, ModConfigSpec spec, UnaryOperator<List<String>> legacyPath) {}

	/** The list of migrations. The order does not matter. */
	private static List<Target> targets() {
		UnaryOperator<List<String>> same = UnaryOperator.identity();
		List<Target> list = new ArrayList<>();
		// Old botania-common.toml split into three files
		list.add(new Target(LEGACY_COMMON, BotaniaConfigSpec.MODULES_FILE, BotaniaConfigSpec.MODULES_SPEC, same));
		list.add(new Target(LEGACY_COMMON, BotaniaConfigSpec.TOGGLES_FILE, BotaniaConfigSpec.TOGGLES_SPEC, same));
		list.add(new Target(LEGACY_COMMON, BotaniaConfigSpec.SERVER_FILE, BotaniaConfigSpec.SERVER_SPEC, same));
		// Slot counts moved out of integrations.sophisticated
		list.add(new Target(LEGACY_COMMON, BotaniaStatsConfigSpec.BACKPACKS_FILE, BotaniaStatsConfigSpec.BACKPACKS_SPEC,
				p -> prefixed(List.of("integrations", "sophisticated", "backpacks"), p)));
		list.add(new Target(LEGACY_COMMON, BotaniaStatsConfigSpec.CHESTS_FILE, BotaniaStatsConfigSpec.CHESTS_SPEC,
				p -> prefixed(List.of("integrations", "sophisticated", "storage"), p)));
		// Old botania-client.toml renamed (client only)
		if (FMLEnvironment.getDist().isClient()) {
			list.add(new Target(LEGACY_CLIENT, BotaniaConfigSpec.GENERAL_FILE, BotaniaConfigSpec.CLIENT_SPEC, same));
		}
		for (Target target : list) {
			if (target.spec() == null) {
				throw new IllegalStateException("Config spec of " + target.newFile() + " is not built yet");
			}
		}
		return list;
	}

	/** Entry point. Safe to call many times; it only does work once and never throws. */
	public static synchronized void migrate() {
		if (done || DatagenModLoader.isRunningDataGen()) {
			return;
		}
		Path configDir;
		List<Target> targets;
		try {
			configDir = FMLPaths.CONFIGDIR.get();
			targets = targets();
		} catch (Throwable t) {
			// Specs not ready yet (class still initialising): try again on the next call
			BotaniaAPI.LOGGER.warn("Config migration could not start yet, will retry", t);
			return;
		}
		done = true;

		Map<String, CommentedConfig> legacyConfigs = new HashMap<>();
		Set<String> usedLegacy = new HashSet<>();
		for (Target target : targets) {
			try {
				if (migrateTarget(configDir, target, legacyConfigs)) {
					usedLegacy.add(target.legacyFile());
				}
			} catch (Exception e) {
				BotaniaAPI.LOGGER.warn("Could not migrate {} to {}, its values keep their defaults", target.legacyFile(), target.newFile(), e);
			}
		}
		for (String file : usedLegacy) {
			backup(configDir.resolve(file));
		}
		for (CommentedConfig config : legacyConfigs.values()) {
			if (config instanceof CommentedFileConfig fileConfig) {
				fileConfig.close();
			}
		}
	}

	/** Returns true if the new file was created. */
	private static boolean migrateTarget(Path configDir, Target target, Map<String, CommentedConfig> legacyConfigs) throws IOException {
		Path legacyPath = configDir.resolve(target.legacyFile());
		Path newPath = configDir.resolve(target.newFile());
		if (!Files.isRegularFile(legacyPath) || Files.exists(newPath)) {
			return false;
		}
		CommentedConfig legacy = legacyConfigs.computeIfAbsent(target.legacyFile(), name -> readLegacy(legacyPath));
		if (legacy == null) {
			return false;
		}

		Map<List<String>, Object> values = new LinkedHashMap<>();
		collect(target.spec().getSpec(), List.of(), legacy, target.legacyPath(), values);
		if (values.isEmpty()) {
			return false;
		}

		Files.createDirectories(newPath.getParent());
		try (CommentedFileConfig out = CommentedFileConfig.builder(newPath, TomlFormat.instance()).charset(StandardCharsets.UTF_8).build()) {
			for (Map.Entry<List<String>, Object> entry : values.entrySet()) {
				out.set(entry.getKey(), entry.getValue());
			}
			out.save();
		}
		BotaniaAPI.LOGGER.info("Migrated {} value(s) from {} to {}", values.size(), target.legacyFile(), target.newFile());
		return true;
	}

	/** Reads an old file; null if it is corrupt (a warning is logged). */
	private static CommentedConfig readLegacy(Path path) {
		try {
			CommentedFileConfig config = CommentedFileConfig.builder(path, TomlFormat.instance()).charset(StandardCharsets.UTF_8).build();
			config.load();
			return config;
		} catch (Exception e) {
			BotaniaAPI.LOGGER.warn("Could not read {} for config migration, skipping it", path, e);
			return null;
		}
	}

	/** Walks a spec and copies every valid old value found at the mapped path. */
	private static void collect(UnmodifiableConfig specNode, List<String> path, CommentedConfig legacy,
			UnaryOperator<List<String>> legacyPath, Map<List<String>, Object> out) {
		for (UnmodifiableConfig.Entry entry : specNode.entrySet()) {
			List<String> entryPath = prefixed(path, List.of(entry.getKey()));
			Object node = entry.getValue();
			if (node instanceof UnmodifiableConfig section) {
				collect(section, entryPath, legacy, legacyPath, out);
			} else if (node instanceof ModConfigSpec.ValueSpec valueSpec) {
				try {
					List<String> oldPath = legacyPath.apply(entryPath);
					if (!legacy.contains(oldPath)) {
						continue;
					}
					Object value = normalize(legacy.get(oldPath), valueSpec);
					if (value != null && valueSpec.test(value)) {
						out.put(entryPath, value);
					} else {
						BotaniaAPI.LOGGER.warn("Ignoring old config value {} = {} (not valid for the new option)", String.join(".", oldPath), legacy.get(oldPath));
					}
				} catch (Exception e) {
					BotaniaAPI.LOGGER.warn("Ignoring old config value for {}", String.join(".", entryPath), e);
				}
			}
		}
	}

	/** TOML numbers can come as any width; convert them to what the option expects. Other types pass through. */
	private static Object normalize(Object raw, ModConfigSpec.ValueSpec spec) {
		if (raw instanceof Number number) {
			Class<?> type = spec.getClazz();
			if (type == Integer.class) {
				double d = number.doubleValue();
				return d == Math.rint(d) && d >= Integer.MIN_VALUE && d <= Integer.MAX_VALUE ? (Object) (int) d : null;
			}
			if (type == Long.class) {
				double d = number.doubleValue();
				return d == Math.rint(d) ? (Object) number.longValue() : null;
			}
			if (type == Double.class) {
				return number.doubleValue();
			}
		}
		return raw;
	}

	private static List<String> prefixed(List<String> prefix, List<String> path) {
		List<String> result = new ArrayList<>(prefix.size() + path.size());
		result.addAll(prefix);
		result.addAll(path);
		return result;
	}

	/** Keeps a copy of an old file, once, never overwriting an earlier backup. */
	private static void backup(Path legacyPath) {
		Path backup = legacyPath.resolveSibling(legacyPath.getFileName() + BACKUP_SUFFIX);
		if (Files.exists(backup)) {
			return;
		}
		try {
			Files.copy(legacyPath, backup);
		} catch (IOException e) {
			BotaniaAPI.LOGGER.warn("Could not back up {} before migration", legacyPath, e);
		}
	}
}

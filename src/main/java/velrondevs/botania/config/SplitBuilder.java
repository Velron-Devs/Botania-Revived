package velrondevs.botania.config;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;
import java.util.function.Predicate;

/**
 * Lets one block of config code define options for several files at once.
 * <p>
 * Section pushes and pops are mirrored on the toggles and server builders, so every option keeps the same path
 * it would have in a single file. {@code define(String, boolean)} (the on/off switches) goes to the toggles
 * builder and every other kind of option goes to the server builder. The modules builder is separate and is
 * used directly through {@link #modules()}.
 * <p>
 * Only the builder methods the mod actually uses are exposed; add more here when needed.
 */
public final class SplitBuilder {
	private final ModConfigSpec.Builder toggles;
	private final ModConfigSpec.Builder server;
	private final ModConfigSpec.Builder modules;

	// Set by comment()/gameRestart() and applied to the next define, like the real builder does.
	private String pendingComment;
	private boolean pendingGameRestart;

	public SplitBuilder(ModConfigSpec.Builder toggles, ModConfigSpec.Builder server, ModConfigSpec.Builder modules) {
		this.toggles = toggles;
		this.server = server;
		this.modules = modules;
	}

	/** Builder of the module on/off file. Sections are not mirrored there. */
	public ModConfigSpec.Builder modules() {
		return modules;
	}

	/** Raw builder of the server file, for third-party code that needs a real builder (e.g. Sophisticated tank configs). Its path is kept in sync. */
	public ModConfigSpec.Builder server() {
		return server;
	}

	public SplitBuilder push(String path) {
		toggles.push(path);
		server.push(path);
		return this;
	}

	public SplitBuilder pop() {
		return pop(1);
	}

	public SplitBuilder pop(int count) {
		toggles.pop(count);
		server.pop(count);
		return this;
	}

	public SplitBuilder comment(String comment) {
		pendingComment = comment;
		return this;
	}

	public SplitBuilder gameRestart() {
		pendingGameRestart = true;
		return this;
	}

	// --- Toggles ---------------------------------------------------------------------------------------------------

	public ModConfigSpec.BooleanValue define(String path, boolean defaultValue) {
		return target(toggles).define(path, defaultValue);
	}

	// --- Server ----------------------------------------------------------------------------------------------------

	public ModConfigSpec.IntValue defineInRange(String path, int defaultValue, int min, int max) {
		return target(server).defineInRange(path, defaultValue, min, max);
	}

	public ModConfigSpec.LongValue defineInRange(String path, long defaultValue, long min, long max) {
		return target(server).defineInRange(path, defaultValue, min, max);
	}

	public ModConfigSpec.DoubleValue defineInRange(String path, double defaultValue, double min, double max) {
		return target(server).defineInRange(path, defaultValue, min, max);
	}

	public <V extends Enum<V>> ModConfigSpec.EnumValue<V> defineEnum(String path, V defaultValue) {
		return target(server).defineEnum(path, defaultValue);
	}

	public <T> ModConfigSpec.ConfigValue<List<? extends T>> defineList(String path, List<? extends T> defaultValue, Predicate<Object> elementValidator) {
		return target(server).defineList(path, defaultValue, elementValidator);
	}

	private ModConfigSpec.Builder target(ModConfigSpec.Builder builder) {
		if (pendingComment != null) {
			builder.comment(pendingComment);
			pendingComment = null;
		}
		if (pendingGameRestart) {
			builder.gameRestart();
			pendingGameRestart = false;
		}
		return builder;
	}
}

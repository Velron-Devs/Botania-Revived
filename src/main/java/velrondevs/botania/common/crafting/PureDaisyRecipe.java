package velrondevs.botania.common.crafting;

import velrondevs.botania.api.recipe.BotaniaRecipe;
import com.google.common.base.Preconditions;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.commands.CacheableFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import velrondevs.botania.api.block_entity.SpecialFlowerBlockEntity;
import velrondevs.botania.api.recipe.StateIngredient;
import velrondevs.botania.registry.BotaniaRecipeTypes;

import java.util.Optional;

public class PureDaisyRecipe implements velrondevs.botania.api.recipe.PureDaisyRecipe {

	public static final int DEFAULT_TIME = 150;

	protected final StateIngredient input;
	protected final BlockState outputState;
	private final int time;
	private final Optional<CacheableFunction> preUpdateFunction;
	private final Optional<CacheableFunction> function;

	public PureDaisyRecipe(StateIngredient input, BlockState state, int time, Optional<CacheableFunction> function) {
		this(input, state, time, Optional.empty(), function);
	}

	public PureDaisyRecipe(StateIngredient input, BlockState state, int time, Optional<CacheableFunction> preUpdateFunction, Optional<CacheableFunction> function) {
		Preconditions.checkArgument(time >= 0, "Time must be nonnegative");
		this.input = input;
		this.outputState = state;
		this.time = time;
		this.preUpdateFunction = preUpdateFunction;
		this.function = function;
	}

	@Override
	public boolean matches(Level world, BlockPos pos, SpecialFlowerBlockEntity pureDaisy, BlockState state) {
		return input.test(state) && outputState != state;
	}

	@Override
	public boolean set(Level world, BlockPos pos, SpecialFlowerBlockEntity pureDaisy) {
		if (!world.isClientSide()) {
			var serverLevel = (ServerLevel) world;
			runFunction(serverLevel, pos, this.preUpdateFunction);
			boolean success = world.setBlockAndUpdate(pos, outputState);
			if (success) {
				runFunction(serverLevel, pos, this.function);
			}
			return success;
		}
		return true;
	}

	/**
	 * Executes the given function (if present and loaded) at the bottom center of the given position.
	 */
	protected static void runFunction(ServerLevel serverLevel, BlockPos pos, Optional<CacheableFunction> function) {
		var server = serverLevel.getServer();
		function.flatMap(f -> f.get(server.getFunctions())).ifPresent(command -> {
			var context = server.getFunctions().getGameLoopSender()
					.withLevel(serverLevel)
					.withPosition(Vec3.atBottomCenterOf(pos));
			server.getFunctions().execute(command, context);
		});
	}

	@Override
	public StateIngredient getInput() {
		return input;
	}

	@Override
	public BlockState getOutputState() {
		return outputState;
	}

	@Override
	public Optional<CacheableFunction> getPreUpdateFunction() {
		return this.preUpdateFunction;
	}

	@Override
	public Optional<CacheableFunction> getSuccessFunction() {
		return this.function;
	}

	@Override
	public int getTime() {
		return time;
	}

	@Override
	public RecipeSerializer<? extends BotaniaRecipe> getSerializer() {
		return BotaniaRecipeTypes.PURE_DAISY_SERIALIZER;
	}

	public static class Serializer implements BotaniaRecipeSerializer<PureDaisyRecipe> {
		public static final MapCodec<PureDaisyRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				StateIngredientHelper.CODEC.fieldOf("input").forGetter(PureDaisyRecipe::getInput),
				StateIngredientHelper.BLOCK_STATE_CODEC.fieldOf("output").forGetter(PureDaisyRecipe::getOutputState),
				Codec.INT.optionalFieldOf("time", DEFAULT_TIME).forGetter(PureDaisyRecipe::getTime),
				CacheableFunction.CODEC.optionalFieldOf("pre_update_function").forGetter(PureDaisyRecipe::getPreUpdateFunction),
				CacheableFunction.CODEC.optionalFieldOf("success_function").forGetter(PureDaisyRecipe::getSuccessFunction)
		).apply(instance, PureDaisyRecipe::new));
		public static final StreamCodec<RegistryFriendlyByteBuf, PureDaisyRecipe> STREAM_CODEC = StreamCodec.composite(
				StateIngredientHelper.STREAM_CODEC, PureDaisyRecipe::getInput,
				ByteBufCodecs.idMapper(Block.BLOCK_STATE_REGISTRY), PureDaisyRecipe::getOutputState,
				ByteBufCodecs.VAR_INT, PureDaisyRecipe::getTime,
				(input, output, time) -> new PureDaisyRecipe(input, output, time, Optional.empty(), Optional.empty()));

		@Override
		public MapCodec<PureDaisyRecipe> codec() {
			return CODEC;
		}

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, PureDaisyRecipe> streamCodec() {
			return STREAM_CODEC;
		}
	}
}

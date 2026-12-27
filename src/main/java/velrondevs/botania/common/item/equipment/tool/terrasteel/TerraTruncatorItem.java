package velrondevs.botania.common.item.equipment.tool.terrasteel;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import org.jetbrains.annotations.NotNull;

import velrondevs.botania.api.BotaniaAPI;
import velrondevs.botania.api.item.SequentialBreaker;
import velrondevs.botania.common.helper.SpatialBitSet;
import velrondevs.botania.common.item.StoneOfTemperanceItem;
import velrondevs.botania.common.item.equipment.tool.BlockStartBreakItem;
import velrondevs.botania.common.item.equipment.tool.ToolCommons;
import velrondevs.botania.common.item.equipment.tool.manasteel.ManasteelAxeItem;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

public class TerraTruncatorItem extends ManasteelAxeItem implements SequentialBreaker, BlockStartBreakItem {

	/**
	 * The number of blocks per tick which the Terra Truncator will collect.
	 */
	private static final int BLOCK_SWAP_RATE = 10;

	/**
	 * The maximum radius (in blocks) which the Terra Truncator will go in order to try and cut down the tree.
	 */
	public static final int BLOCK_RANGE = 32;

	/**
	 * The maximum number of crown blocks (leaves, wart blocks, ...) which the Terra Truncator will go through once
	 * a trunk block is encountered.
	 */
	private static final int LEAF_BLOCK_RANGE = 3;

	private static final int MANA_PER_DAMAGE = 100;

	/**
	 * Represents a map of dimension IDs to a set of all block swappers active in that dimension.
	 */
	private static final Map<ResourceKey<Level>, Set<BlockSwapper>> blockSwappers = new HashMap<>();

	/**
	 * Toggled during the block swapper ticking to prevent adding more of them during the map iteration.
	 */
	private static boolean tickingSwappers = false;

	public TerraTruncatorItem(Properties props) {
		super(BotaniaAPI.instance().getTerrasteelItemTier(), 5.0F, -3.0F, props);
	}

	protected TerraTruncatorItem(ToolMaterial material, Properties props) {
		super(material, 5.0F, -3.0F, props);
	}

	protected int fellingRange() {
		return BLOCK_RANGE;
	}

	protected int fellingSpeed() {
		return BLOCK_SWAP_RATE;
	}

	public static boolean shouldBreak(Player player) {
		return !player.isShiftKeyDown() && !StoneOfTemperanceItem.hasTemperanceActive(player);
	}

	/**
	 * Trunk blocks: all logs and stems (this includes crimson and warped stems), mangrove roots and the stems of huge
	 * mushrooms.
	 */
	public static boolean isTrunkBlock(BlockState state) {
		return state.is(BlockTags.LOGS)
				|| state.is(Blocks.MANGROVE_ROOTS)
				|| state.is(Blocks.MUSHROOM_STEM);
	}

	/**
	 * Crown blocks: leaves, the blocks that make up the crowns of huge nether fungi and the caps of huge mushrooms.
	 */
	public static boolean isCrownBlock(BlockState state) {
		return state.is(BlockTags.LEAVES)
				|| state.is(Blocks.NETHER_WART_BLOCK)
				|| state.is(Blocks.WARPED_WART_BLOCK)
				|| state.is(Blocks.SHROOMLIGHT)
				|| state.is(Blocks.BROWN_MUSHROOM_BLOCK)
				|| state.is(Blocks.RED_MUSHROOM_BLOCK);
	}

	@Override
	public boolean onBlockStartBreak(ItemStack stack, BlockPos pos, Player player) {
		BlockHitResult raycast = ToolCommons.raytraceFromEntity(player, 10, false);
		if (raycast.getType() == HitResult.Type.BLOCK) {
			Direction face = raycast.getDirection();
			breakOtherBlock(player, stack, pos, pos, face);
			if (player.isSecondaryUseActive()) {
				BotaniaAPI.instance().breakOnAllCursors(player, stack, pos, face);
			}
		}

		return false;
	}

	@Override
	public int getManaPerDamage() {
		return MANA_PER_DAMAGE;
	}

	@Override
	public void breakOtherBlock(Player player, ItemStack stack, BlockPos pos, BlockPos originPos, Direction side) {
		if (shouldBreak(player) && !tickingSwappers) {
			addBlockSwapper(player.level(), player, stack, pos, fellingRange(), fellingSpeed());
		}
	}

	public static void onTickEnd(ServerLevel world) {
		ResourceKey<Level> dim = world.dimension();
		if (blockSwappers.containsKey(dim)) {
			tickingSwappers = true;
			Set<BlockSwapper> swappers = blockSwappers.get(dim);

			// Iterate through all of our swappers, removing any which no longer need to tick.
			swappers.removeIf(next -> next == null || !next.tick());
			tickingSwappers = false;
		}
	}

	/**
	 * Adds a new block swapper to the provided world as the provided player.
	 * Block swappers are only added on the server.
	 */
	private static void addBlockSwapper(Level world, Player player, ItemStack stack, BlockPos origCoords, int range, int speed) {
		// Block swapper registration should only occur on the server
		if (world.isClientSide()) {
			return;
		}

		BlockSwapper swapper = new BlockSwapper(world, player, stack, origCoords,
				// only cut down entire trees when starting with the trunk, but still support multi-break via Loki ring
				isTrunkBlock(world.getBlockState(origCoords)) ? range : 1,
				speed);

		ResourceKey<Level> dim = world.dimension();
		blockSwappers.computeIfAbsent(dim, d -> new HashSet<>()).add(swapper);
	}

	/**
	 * A block swapper for the Terra Truncator, which (mostly) uses a standard Breadth First Search to try and cut down
	 * trees. The Terra Truncator will look up to the felling range to find trunk blocks to cut down (only cutting down
	 * diagonally adjacent blocks, so it doesn't jump through the air).
	 * The crown of trees receives special handling to ensure only leaves (or corresponding blocks for other large
	 * tree-like plants) are broken that likely belong to the same tree. For actual leaves, a depth-first search is
	 * performed to collect all leaves "supported" by the log currently being broken. (As in, the distance property of
	 * those leaves would likely increase by breaking the log. This is necessary to properly cut down the crown of e.g.
	 * large jungle trees.) For other types of crown blocks (huge mushrooms and huge nether fungi) the breadth-first
	 * search includes any crown blocks that are within {@link #LEAF_BLOCK_RANGE} of any broken trunk block, as long as
	 * they can be reached within the standard range.
	 */
	private static class BlockSwapper {

		private final Level world;
		private final Player player;
		private final ItemStack truncator;
		private final int speed;
		/**
		 * Set of any block positions with trunk blocks close enough to consider breaking crown blocks.
		 */
		private final SpatialBitSet validCrownOffsets;
		/**
		 * Positions we already considered (and either accepted or rejected) for block breaking.
		 * Values are stored as longs for compactness.
		 */
		private final LongSet consideredOffsets = new LongOpenHashSet();
		/**
		 * The priority queue of all possible candidates for swapping.
		 */
		private final PriorityQueue<SwapCandidate> candidateQueue = new PriorityQueue<>();

		/**
		 * Creates a new block swapper with the provided parameters. At this point the initial block is not removed yet.
		 */
		public BlockSwapper(Level world, Player player, ItemStack truncator, BlockPos origCoords, int range, int speed) {
			this.world = world;
			this.player = player;
			this.truncator = truncator;
			this.speed = speed;
			this.validCrownOffsets = new SpatialBitSet(origCoords);

			// Add the origin to our candidate queue with the original range
			addToQueue(origCoords, range);
			if (isTrunkBlock(world.getBlockState(origCoords))) {
				// ensure we can break any leaves around this log if it's the only log around
				validCrownOffsets.setCubeAround(origCoords, LEAF_BLOCK_RANGE);
			}
			// Note: Leaves only update their distance from the nearest log in the tick after breaking the log.
		}

		/**
		 * Iterate over the queue of blocks to break. For each block broken this way, consider its (diagonal) neighbors
		 * as additional blocks to break. Only up to the swapper's speed blocks are broken each tick.
		 *
		 * @return {@code true} if there are more blocks to break in the queue, {@code false} otherwise.
		 */
		public boolean tick() {
			for (int remainingSwaps = speed; remainingSwaps > 0; remainingSwaps--) {
				if (candidateQueue.isEmpty()) {
					// looks like we're done already
					return false;
				}
				SwapCandidate cand = candidateQueue.poll();

				// Note: the initially broken block will already be gone at this point
				BlockState stateToBreak = world.getBlockState(cand.coordinates);

				// Perform the break and then look at the adjacent blocks.
				ToolCommons.removeBlockWithDrops(player, truncator, world, cand.coordinates,
						state -> isTrunkBlock(state) || isCrownBlock(state));

				considerAdjacentBlocks(cand.coordinates, cand.range - 1,
						// since the initial block may be gone, we can't reliably check for a trunk block here
						!isCrownBlock(stateToBreak));
			}

			return !candidateQueue.isEmpty();
		}

		/**
		 * Check the adjacent blocks, including diagonal ones, to propagate the block breaking into.
		 * If leaves are found this way, recursively search for all leaves that appear to be "supported" from here.
		 * If searching from a crown block, we ignore any trunk blocks found this way, as they probably belong to a
		 * different tree. If they do belong to the same tree, they will be found through other blocks eventually.
		 */
		private void considerAdjacentBlocks(BlockPos pos, int rangeRemaining, boolean considerTrunkBlocks) {
			if (rangeRemaining <= 0) {
				// can't reach anything else from here
				return;
			}

			for (BlockPos adjacentPos : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
				long adjacentPosLong = adjacentPos.asLong();
				if (consideredOffsets.contains(adjacentPosLong)) {
					// already considered before
					continue;
				}

				BlockState consideredState = world.getBlockState(adjacentPos);
				boolean adjacentTrunk = isTrunkBlock(consideredState);
				boolean adjacentCrown = isCrownBlock(consideredState);
				if (considerTrunkBlocks && adjacentTrunk) {
					// expand crown block search area, in case of valid non-leaf blocks
					validCrownOffsets.setCubeAround(adjacentPos, LEAF_BLOCK_RANGE);
				} else if (!adjacentCrown || !validCrownOffsets.isSet(adjacentPos)) {
					// not going to propagate block breaking to here (yet?)
					if (!adjacentCrown && !adjacentTrunk) {
						// not interested in this block at all
						consideredOffsets.add(adjacentPosLong);
					}
					continue;
				}
				addToQueue(adjacentPos, rangeRemaining);

				if (consideredState.is(BlockTags.LEAVES) && consideredState.hasProperty(LeavesBlock.DISTANCE)) {
					// visit adjacent leaves, only traversing to leaves that have a higher distance
					considerAdjacentLeaves(adjacentPos, consideredState.getValue(LeavesBlock.DISTANCE), LeavesBlock.DECAY_DISTANCE);
				}
			}
		}

		/**
		 * Depth-first recursive search over all leaves blocks with a distance that indicates they are "supported" by
		 * the block we started the search from. We search over all of them immediately since this happens before they
		 * update their distance after their "supporting" log was removed.
		 */
		private void considerAdjacentLeaves(BlockPos pos, int startDist, int remainingRange) {
			if (startDist == LeavesBlock.DECAY_DISTANCE || remainingRange <= 0) {
				// no more leaves to reach from here
				return;
			}
			int expectedDist = startDist + 1;
			BlockPos.MutableBlockPos adjacentPos = new BlockPos.MutableBlockPos();
			for (Direction dir : Direction.values()) {
				adjacentPos.setWithOffset(pos, dir);
				if (consideredOffsets.contains(adjacentPos.asLong())) {
					// we already looked at this position before
					continue;
				}
				BlockState state = world.getBlockState(adjacentPos);
				if (!state.is(BlockTags.LEAVES) || !state.hasProperty(LeavesBlock.DISTANCE)) {
					continue;
				}
				int actualDist = state.getValue(LeavesBlock.DISTANCE);
				if (expectedDist != actualDist) {
					// this leaves block is not "supported" by the one we started from
					continue;
				}
				addToQueue(adjacentPos, remainingRange);
				if (startDist < LeavesBlock.DECAY_DISTANCE) {
					considerAdjacentLeaves(adjacentPos, expectedDist, remainingRange - 1);
				}
			}
		}

		private void addToQueue(BlockPos adjacentPos, int range) {
			candidateQueue.offer(new SwapCandidate(adjacentPos.immutable(), range,
					(byte) world.getRandom().nextInt(Byte.MAX_VALUE)));
			consideredOffsets.add(adjacentPos.asLong());
		}

		/**
		 * Represents a potential candidate for swapping/removal. Sorted by range (where a larger range is more
		 * preferable). As we're using a priority queue, which is a min-heap internally, larger ranges are considered
		 * "smaller" than smaller ranges (so they show up in the min-heap first).
		 *
		 * @param coordinates The coordinates of this candidate.
		 * @param range       The remaining range of this candidate.
		 */
		public record SwapCandidate(BlockPos coordinates, int range, byte randomness) implements Comparable<SwapCandidate> {
			@Override
			public int compareTo(@NotNull SwapCandidate other) {
				// Aka, a bigger range implies a smaller value, meaning
				// bigger ranges will be preferred in a min-heap
				int diff = other.range - this.range;
				if (diff == 0) {
					return other.randomness - this.randomness;
				}
				return diff;
			}
		}
	}

}

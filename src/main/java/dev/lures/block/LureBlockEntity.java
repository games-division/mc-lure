// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.
package dev.lures.block;

import dev.lures.registry.ModBlocks;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * A lure block's frames; the bottom block of a stack also does the calling (owner, 2026-12-12). The stack's frames are
 * grouped by item: each group calls the animals its item stands for, from 8 blocks per frame (a chunk across) (up to {@link #MAX_RANGE}).
 * Every {@link #PERIOD} ticks the next group in turn calls one animal, the furthest in range (grown ones for a lure two
 * or more high, young ones for one block), to walk here. One that makes no headway is skipped for a while.
 */
public class LureBlockEntity extends BlockEntity implements Frames.Holder {
	public static final int RANGE_PER_FRAME = 8; // half a chunk each way: one frame covers a chunk (owner)
	public static final int MAX_RANGE = 32; // four frames: the strongest lure (owner)
	/** A lit redstone torch on the head doubles every frame's reach (owner, 2026-12-12). */
	public static final int BOOST = 2;
	public static final int MAX_HEIGHT = 4;
	public static final int PERIOD = 300; // 15 s between calls (owner, 2026-12-12; was 30 s)
	private static final int ARRIVED = 3;
	static final int PATIENCE = 400; // 20 s to make headway
	static final int GIVE_UP_FOR = 6000; // 5 min

	private final Frames frames = new Frames();
	private UUID called;
	private long calledAt, nextCall;
	private double bestDist;
	private int turn;
	private final Map<UUID, Long> givenUp = new HashMap<>();

	public LureBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlocks.LURE_ENTITY, pos, state);
	}

	@Override
	public Frames frames() {
		return frames;
	}

	@Override
	public boolean canFrame(BlockState state, Direction face) {
		return face.getAxis().isHorizontal() && state.getValue(LureBlock.TOP); // frames hang on the head (the top block)
	}

	/** A post stacked on top takes over as the head: the frames move up to it. */
	void takeFramesFrom(LureBlockEntity below) {
		for (Direction d : Direction.Plane.HORIZONTAL) {
			if (below.frames.has(d)) {
				frames.set(d, true);
				frames.setItem(d, below.frames.item(d));
				below.frames.set(d, false);
			}
		}
		below.framesChanged();
		framesChanged();
	}

	@Override
	public void framesChanged() {
		setChanged();
		if (level != null) {
			level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
		}
	}

	// ---- the stack -----------------------------------------------------------------------------------------

	private boolean isBottom() {
		return level != null && !level.getBlockState(worldPosition.below()).is(getBlockState().getBlock());
	}

	/** The lure blocks of this stack, bottom up (this one is the bottom). */
	private List<LureBlockEntity> stack() {
		List<LureBlockEntity> out = new ArrayList<>();
		BlockPos p = worldPosition;
		while (out.size() < MAX_HEIGHT && level.getBlockEntity(p) instanceof LureBlockEntity be) {
			out.add(be);
			p = p.above();
		}
		return out;
	}

	/** Each framed item and how many frames hold it, in the order first seen. */
	private Map<Item, Integer> groups(List<LureBlockEntity> stack) {
		return groupsOf(stack.stream().map(be -> be.frames).toList());
	}

	static Map<Item, Integer> groupsOf(List<Frames> stack) {
		Map<Item, Integer> g = new LinkedHashMap<>();
		for (Frames fr : stack) {
			for (Direction d : Direction.Plane.HORIZONTAL) {
				ItemStack f = fr.item(d);
				if (!f.isEmpty()) {
					g.merge(f.getItem(), 1, Integer::sum);
				}
			}
		}
		return g;
	}

	/**
	 * Redstone (owner, 2026-12-12): a lure with no redstone attached is always on. With redstone attached (a redstone
	 * torch on the head, or a redstone line, lever, button, plate, repeater, redstone block... next to or under the base)
	 * it's on only while it has a signal, and then it also reaches twice as far.
	 */
	private boolean redstoneAttached(List<LureBlockEntity> stack) {
		BlockPos base = stack.get(0).worldPosition;
		if (level.getBlockState(stack.get(stack.size() - 1).worldPosition.above()).is(net.minecraft.world.level.block.Blocks.REDSTONE_TORCH)) {
			return true;
		}
		for (Direction d : Direction.values()) {
			if (d != Direction.UP && level.getBlockState(base.relative(d)).isSignalSource()) {
				return true;
			}
		}
		return level.hasNeighborSignal(base); // e.g. powered through a solid block next to it
	}

	/** Has a signal: a lit redstone torch on the head, or redstone power into the base. */
	private boolean powered(List<LureBlockEntity> stack) {
		BlockState above = level.getBlockState(stack.get(stack.size() - 1).worldPosition.above());
		boolean torch = above.is(net.minecraft.world.level.block.Blocks.REDSTONE_TORCH) && above.getValue(net.minecraft.world.level.block.RedstoneTorchBlock.LIT);
		return torch || level.hasNeighborSignal(stack.get(0).worldPosition);
	}

	/** Switched off: redstone is attached but there's no signal. */
	private boolean off(List<LureBlockEntity> stack) {
		return redstoneAttached(stack) && !powered(stack);
	}

	/** Double reach: on by redstone. */
	private boolean boosted(List<LureBlockEntity> stack) {
		return powered(stack);
	}

	/** Frames on the stack with nothing in them: each one amplifies every item group (owner, 2026-12-12). */
	private static int emptyFrames(List<LureBlockEntity> stack) {
		return emptyFramesOf(stack.stream().map(be -> be.frames).toList());
	}

	static int emptyFramesOf(List<Frames> stack) {
		int n = 0;
		for (Frames fr : stack) {
			for (Direction d : Direction.Plane.HORIZONTAL) {
				if (fr.has(d) && fr.item(d).isEmpty()) {
					n++;
				}
			}
		}
		return n;
	}

	/** Reach for an item group: 8 blocks per frame holding that item and per empty frame, up to 32; doubled by redstone. */
	private int range(List<LureBlockEntity> stack, int frames) {
		return reach(frames, emptyFrames(stack), boosted(stack));
	}

	static int reach(int groupFrames, int emptyFrames, boolean boosted) {
		return Math.min(MAX_RANGE, RANGE_PER_FRAME * (groupFrames + emptyFrames)) * (boosted ? BOOST : 1);
	}

	/** Height picks the age: one block calls young mobs, two or more grown ones. */
	static boolean callsGrown(int height) {
		return height >= 2;
	}

	// ---- calling -------------------------------------------------------------------------------------------

	void serverTick(ServerLevel level, BlockPos pos) {
		long now = level.getGameTime();
		if (now % 20 != 0 || !isBottom()) {
			return;
		}
		if (off(stack())) {
			if (called != null && level.getEntity(called) instanceof net.minecraft.world.entity.Mob m) {
				dev.lures.ai.LureGoal.release(m); // switched off: let it go
			}
			called = null;
			return;
		}
		if (called != null && !keepCalling(level, pos, now)) {
			called = null;
		}
		if (called == null && now >= nextCall) {
			List<LureBlockEntity> stack = stack();
			Map<Item, Integer> g = groups(stack);
			if (!g.isEmpty()) {
				List<Item> items = new ArrayList<>(g.keySet());
				Item item = items.get(Math.floorMod(turn++, items.size()));
				callFurthest(level, pos, now, new ItemStack(item), range(stack, g.get(item)), callsGrown(stack.size()));
			}
			nextCall = now + PERIOD;
		}
	}

	private boolean keepCalling(ServerLevel level, BlockPos pos, long now) {
		if (!(level.getEntity(called) instanceof net.minecraft.world.entity.Mob a) || !a.isAlive()) {
			return false;
		}
		double d = Math.sqrt(a.distanceToSqr(Vec3.atCenterOf(pos)));
		if (d <= ARRIVED) {
			// Arrived: let it go, free to wander off. It's a valid target again, but being close it won't be the furthest
			// while there are others to call (owner, 2026-12-12).
			dev.lures.ai.LureGoal.release(a);
			return false;
		}
		if (d < bestDist - 1) {
			bestDist = d;
			calledAt = now;
		} else if (now - calledAt > PATIENCE) {
			dev.lures.ai.LureGoal.release(a);
			givenUp.put(called, now + GIVE_UP_FOR);
			nextCall = now;
			return false;
		}
		dev.lures.ai.LureGoal.steer(a, pos);
		return true;
	}

	private void callFurthest(ServerLevel level, BlockPos pos, long now, ItemStack item, int range, boolean adults) {
		givenUp.values().removeIf(until -> until < now);
		net.minecraft.world.entity.Mob best = null;
		double bestD = ARRIVED * 2;
		for (net.minecraft.world.entity.Mob a : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new AABB(pos).inflate(range, 8, range),
				net.minecraft.world.entity.Mob::isAlive)) {
			if (a.isBaby() == adults || givenUp.containsKey(a.getUUID()) || !dev.lures.LureTargets.matches(a, item) || a.isPassenger() || a.isVehicle()
					|| (a instanceof Leashable l && l.isLeashed()) || (a instanceof TamableAnimal t && t.isOrderedToSit())) {
				continue;
			}
			double d = Math.sqrt(a.distanceToSqr(Vec3.atCenterOf(pos)));
			if (d > bestD && d <= range) {
				bestD = d;
				best = a;
			}
		}
		if (best != null) {
			called = best.getUUID();
			calledAt = now;
			bestDist = bestD;
			dev.lures.ai.LureGoal.steer(best, pos);
		}
	}

	public Component status(ServerLevel level) {
		List<LureBlockEntity> stack = stack();
		Map<Item, Integer> g = groups(stack);
		Component age = Component.translatable(callsGrown(stack.size()) ? "status.lures.lure_adults" : "status.lures.lure_young");
		if (off(stack)) {
			return Component.translatable("status.lures.lure_off", age);
		}
		if (g.isEmpty()) {
			return Component.translatable("status.lures.lure_no_frames", age);
		}
		net.minecraft.network.chat.MutableComponent line = Component.translatable(boosted(stack) ? "status.lures.lure_calls_boosted"
				: "status.lures.lure_calls", age);
		for (Map.Entry<Item, Integer> e : g.entrySet()) {
			line.append(" ").append(Component.translatable("status.lures.lure_group", new ItemStack(e.getKey()).getHoverName(),
					range(stack, e.getValue())));
		}
		if (called != null && level.getEntity(called) instanceof net.minecraft.world.entity.Mob a) {
			line.append(" ").append(Component.translatable("status.lures.lure_calling", a.getType().getDescription(),
					(int) Math.sqrt(a.distanceToSqr(Vec3.atCenterOf(worldPosition)))));
		}
		return line;
	}

	// ---- saving and sync -----------------------------------------------------------------------------------

	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		super.preRemoveSideEffects(pos, state);
		if (level != null) {
			frames.dropAll(level, pos);
		}
	}

	@Override
	protected void saveAdditional(ValueOutput out) {
		super.saveAdditional(out);
		frames.save(out);
	}

	@Override
	protected void loadAdditional(ValueInput in) {
		super.loadAdditional(in);
		frames.load(in);
	}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
		CompoundTag tag = new CompoundTag();
		frames.writeSync(tag);
		return tag;
	}
}

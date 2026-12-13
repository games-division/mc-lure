// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.
package dev.lures.block;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.lures.TestBootstrap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** The README's reach, height and timing rules for a lure. */
class LureRulesTest {
	private static final List<Direction> SIDES = List.of(Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST);

	@BeforeAll
	static void boot() {
		TestBootstrap.init();
	}

	/** A head with a frame on a side per entry, in N/E/S/W order; null for an empty frame. */
	private static Frames head(Item... items) {
		Frames f = new Frames();
		for (int i = 0; i < items.length; i++) {
			f.set(SIDES.get(i), true);
			if (items[i] != null) {
				f.setItem(SIDES.get(i), new ItemStack(items[i]));
			}
		}
		return f;
	}

	/** The reach the lure gives an item's group, as the block entity works it out. */
	private static int reachOf(Frames head, Item item, boolean boosted) {
		Map<Item, Integer> g = LureBlockEntity.groupsOf(List.of(head));
		return LureBlockEntity.reach(g.get(item), LureBlockEntity.emptyFramesOf(List.of(head)), boosted);
	}

	// ---- reach ---------------------------------------------------------------------------------------------

	@Test
	void readmeExamples() {
		assertEquals(8, reachOf(head(Items.WHEAT), Items.WHEAT, false), "wheat x1 calls cows from 8 blocks");
		assertEquals(16, reachOf(head(Items.WHEAT, Items.WHEAT), Items.WHEAT, false), "wheat x2 from 16");
		assertEquals(32, reachOf(head(Items.WHEAT, null, null, null), Items.WHEAT, false), "wheat x1 plus three empty frames from 32");
		assertEquals(64, reachOf(head(Items.WHEAT, null, null, null), Items.WHEAT, true), "the same with a lit redstone torch from 64");
	}

	@Test
	void eightBlocksPerMatchingFrame() {
		for (int n = 1; n <= 4; n++) {
			assertEquals(8 * n, LureBlockEntity.reach(n, 0, false));
		}
	}

	@Test
	void emptyFramesAddEightToEveryGroup() {
		Frames h = head(Items.WHEAT, Items.GUNPOWDER, null, null);
		assertEquals(24, reachOf(h, Items.WHEAT, false));
		assertEquals(24, reachOf(h, Items.GUNPOWDER, false));
	}

	@Test
	void reachIsCappedAt32And64WithRedstone() {
		assertEquals(32, LureBlockEntity.MAX_RANGE);
		assertEquals(32, LureBlockEntity.reach(4, 0, false));
		assertEquals(32, LureBlockEntity.reach(3, 4, false));
		assertEquals(32, LureBlockEntity.reach(8, 8, false), "frames on lower posts don't push past the cap");
		assertEquals(64, LureBlockEntity.reach(4, 0, true));
		assertEquals(64, LureBlockEntity.reach(8, 8, true));
	}

	@Test
	void redstoneDoublesEveryReach() {
		for (int frames = 1; frames <= 4; frames++) {
			for (int empty = 0; empty + frames <= 4; empty++) {
				assertEquals(2 * LureBlockEntity.reach(frames, empty, false), LureBlockEntity.reach(frames, empty, true));
			}
		}
	}

	// ---- groups --------------------------------------------------------------------------------------------

	@Test
	void differentItemsMakeSeparateGroups() {
		Map<Item, Integer> g = LureBlockEntity.groupsOf(List.of(head(Items.WHEAT, Items.GUNPOWDER, Items.WHEAT, null)));
		assertEquals(List.of(Items.WHEAT, Items.GUNPOWDER), List.copyOf(g.keySet()), "groups in the order first seen");
		assertEquals(2, g.get(Items.WHEAT));
		assertEquals(1, g.get(Items.GUNPOWDER));
	}

	@Test
	void emptyFramesAndBareSidesMakeNoGroup() {
		assertTrue(LureBlockEntity.groupsOf(List.of(head(null, null))).isEmpty(), "nothing framed: nothing to call");
		assertTrue(LureBlockEntity.groupsOf(List.of(new Frames())).isEmpty());
		assertEquals(2, LureBlockEntity.emptyFramesOf(List.of(head(null, Items.WHEAT, null))));
		assertEquals(0, LureBlockEntity.emptyFramesOf(List.of(new Frames())), "a side with no frame isn't an empty frame");
	}

	@Test
	void framesAcrossTheStackCount() {
		Frames lower = head(Items.WHEAT, null);
		Frames upper = head(Items.WHEAT);
		assertEquals(2, LureBlockEntity.groupsOf(List.of(lower, upper)).get(Items.WHEAT));
		assertEquals(1, LureBlockEntity.emptyFramesOf(List.of(lower, upper)));
	}

	// ---- height and timing ---------------------------------------------------------------------------------

	@Test
	void heightPicksTheAge() {
		assertFalse(LureBlockEntity.callsGrown(1), "1 block: young");
		for (int h = 2; h <= LureBlockEntity.MAX_HEIGHT; h++) {
			assertTrue(LureBlockEntity.callsGrown(h), h + " blocks: grown");
		}
	}

	@Test
	void timing() {
		assertEquals(15 * 20, LureBlockEntity.PERIOD, "one call every 15 seconds");
		assertEquals(0, LureBlockEntity.PERIOD % 20, "calls line up with the once-a-second check");
		assertEquals(20 * 20, LureBlockEntity.PATIENCE, "no headway for 20 seconds");
		assertEquals(5 * 60 * 20, LureBlockEntity.GIVE_UP_FOR, "skipped for 5 minutes");
	}
}

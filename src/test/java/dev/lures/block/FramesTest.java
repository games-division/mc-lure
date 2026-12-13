// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.
package dev.lures.block;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.lures.TestBootstrap;
import net.minecraft.core.Direction;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** A lure head's frames: one item each, and what's kept across saves and client updates. */
class FramesTest {
	@BeforeAll
	static void boot() {
		TestBootstrap.init();
	}

	@Test
	void aNewHeadHasNoFrames() {
		Frames f = new Frames();
		for (Direction d : Direction.values()) {
			assertFalse(f.has(d));
			assertTrue(f.item(d).isEmpty());
		}
		assertFalse(f.filtering());
	}

	@Test
	void framesHangOnTheFourSidesOnly() {
		Frames f = new Frames();
		for (Direction d : Direction.Plane.HORIZONTAL) {
			f.set(d, true);
		}
		assertTrue(f.has(Direction.NORTH) && f.has(Direction.EAST) && f.has(Direction.SOUTH) && f.has(Direction.WEST));
		assertFalse(f.has(Direction.UP));
		assertFalse(f.has(Direction.DOWN));
	}

	@Test
	void aFrameHoldsOneItem() {
		Frames f = new Frames();
		f.set(Direction.NORTH, true);
		ItemStack hand = new ItemStack(Items.WHEAT, 64);
		f.setItem(Direction.NORTH, hand);
		assertEquals(1, f.item(Direction.NORTH).getCount(), "putting an item in uses one");
		assertEquals(64, hand.getCount(), "the frame keeps its own copy");
		assertTrue(f.item(Direction.NORTH).is(Items.WHEAT));
		assertTrue(f.filtering());
		f.item(Direction.NORTH).shrink(1);
		assertTrue(f.item(Direction.NORTH).is(Items.WHEAT), "item() hands out a copy");
	}

	@Test
	void takingTheFrameOffDropsItsItem() {
		Frames f = new Frames();
		f.set(Direction.EAST, true);
		f.setItem(Direction.EAST, new ItemStack(Items.GUNPOWDER));
		f.set(Direction.EAST, false);
		assertFalse(f.has(Direction.EAST));
		assertTrue(f.item(Direction.EAST).isEmpty());
		f.set(Direction.EAST, true);
		assertTrue(f.item(Direction.EAST).isEmpty(), "a refitted frame starts empty");
		assertFalse(f.filtering());
	}

	@Test
	void anItemWithoutAFrameDoesNothing() {
		Frames f = new Frames();
		f.setItem(Direction.SOUTH, new ItemStack(Items.WHEAT));
		assertTrue(f.item(Direction.SOUTH).isEmpty());
		assertFalse(f.filtering());
	}

	private static Frames sample() {
		Frames f = new Frames();
		f.set(Direction.NORTH, true);
		f.setItem(Direction.NORTH, new ItemStack(Items.WHEAT));
		f.set(Direction.WEST, true); // empty frame
		f.set(Direction.SOUTH, true);
		f.setItem(Direction.SOUTH, new ItemStack(Items.ROTTEN_FLESH));
		return f;
	}

	private static void assertSameFrames(Frames expected, Frames actual) {
		for (Direction d : Direction.Plane.HORIZONTAL) {
			assertEquals(expected.has(d), actual.has(d), d.toString());
			assertTrue(ItemStack.matches(expected.item(d), actual.item(d)), d.toString());
		}
	}

	@Test
	void saveAndLoadKeepsFramesAndItems() {
		var registries = VanillaRegistries.createWorldLookup();
		TagValueOutput out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
		sample().save(out);
		Frames back = new Frames();
		back.load(TagValueInput.create(ProblemReporter.DISCARDING, registries, out.buildResult()));
		assertSameFrames(sample(), back);
	}

	@Test
	void clientSyncKeepsFramesAndItems() {
		CompoundTag tag = new CompoundTag();
		sample().writeSync(tag);
		Frames back = new Frames();
		back.load(TagValueInput.create(ProblemReporter.DISCARDING, VanillaRegistries.createWorldLookup(), tag));
		assertSameFrames(sample(), back);
	}
}

// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.
package dev.lures;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** The README's "Animals: key items" table. */
class AnimalKeysTest {
	@BeforeAll
	static void boot() {
		TestBootstrap.init();
	}

	/** The README's key table, row by row. */
	private static Map<Item, List<EntityType<?>>> readmeTable() {
		Map<Item, List<EntityType<?>>> t = new LinkedHashMap<>();
		t.put(Items.WHEAT, List.of(EntityTypes.COW));
		t.put(Items.RED_MUSHROOM, List.of(EntityTypes.MOOSHROOM));
		t.put(Items.WOOL.white(), List.of(EntityTypes.SHEEP));
		t.put(Items.GOAT_HORN, List.of(EntityTypes.GOAT));
		t.put(Items.POTATO, List.of(EntityTypes.PIG));
		t.put(Items.DANDELION, List.of(EntityTypes.RABBIT));
		t.put(Items.WHEAT_SEEDS, List.of(EntityTypes.CHICKEN));
		t.put(Items.GOLDEN_CARROT, List.of(EntityTypes.HORSE));
		t.put(Items.CHEST, List.of(EntityTypes.DONKEY));
		t.put(Items.HAY_BLOCK, List.of(EntityTypes.LLAMA, EntityTypes.TRADER_LLAMA));
		t.put(Items.BONE, List.of(EntityTypes.WOLF));
		t.put(Items.COD, List.of(EntityTypes.CAT));
		t.put(Items.SALMON, List.of(EntityTypes.OCELOT));
		t.put(Items.CACTUS, List.of(EntityTypes.CAMEL));
		t.put(Items.TORCHFLOWER_SEEDS, List.of(EntityTypes.SNIFFER));
		t.put(Items.SEAGRASS, List.of(EntityTypes.TURTLE));
		t.put(Items.SLIME_BALL, List.of(EntityTypes.FROG));
		t.put(Items.TROPICAL_FISH_BUCKET, List.of(EntityTypes.AXOLOTL));
		t.put(Items.HONEYCOMB, List.of(EntityTypes.BEE));
		t.put(Items.SWEET_BERRIES, List.of(EntityTypes.FOX));
		t.put(Items.BAMBOO, List.of(EntityTypes.PANDA));
		t.put(Items.WARPED_FUNGUS, List.of(EntityTypes.STRIDER));
		t.put(Items.CRIMSON_FUNGUS, List.of(EntityTypes.HOGLIN));
		t.put(Items.SPIDER_EYE, List.of(EntityTypes.ARMADILLO));
		t.put(Items.NAUTILUS_SHELL, List.of(EntityTypes.NAUTILUS));
		return t;
	}

	@Test
	void everyKeyCallsJustItsAnimal() {
		readmeTable().forEach((item, animals) -> assertEquals(animals, AnimalKeys.animalsFor(item), item.toString()));
	}

	@Test
	void theTableHasNoOtherKeys() {
		assertEquals(readmeTable().keySet(), AnimalKeys.KEYS.keySet());
	}

	@Test
	void eachAnimalHasOneKey() {
		Set<EntityType<?>> seen = new HashSet<>();
		for (List<EntityType<?>> animals : AnimalKeys.KEYS.values()) {
			for (EntityType<?> a : animals) {
				assertTrue(seen.add(a), a + " has more than one key item");
			}
		}
	}

	@Test
	void anyWoolCallsSheep() {
		int colours = 0;
		for (Item item : BuiltInRegistries.ITEM) {
			if (new ItemStack(item).is(ItemTags.WOOL)) {
				colours++;
				assertEquals(List.of(EntityTypes.SHEEP), AnimalKeys.animalsFor(item), item.toString());
				assertEquals(List.of(EntityTypes.SHEEP), AnimalKeys.animalsFor(new ItemStack(item, 64)));
			}
		}
		assertEquals(16, colours);
	}

	@Test
	void otherItemsAreNotKeys() {
		for (Item item : List.of(Items.CARROT, Items.BEETROOT, Items.MELON_SEEDS, Items.GOLDEN_APPLE, Items.BEEF, Items.GLOW_BERRIES,
				Items.POPPY, Items.GUNPOWDER, Items.ARROW, Items.STONE, Items.AIR, Items.CARPET.white())) {
			assertTrue(AnimalKeys.animalsFor(item).isEmpty(), item.toString());
		}
		assertTrue(AnimalKeys.animalsFor(ItemStack.EMPTY).isEmpty());
	}
}

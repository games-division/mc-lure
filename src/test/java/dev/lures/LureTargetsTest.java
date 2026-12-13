// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.
package dev.lures;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * What a framed item calls (README "What a framed item calls" and the "Monsters: their drop" table): an animal's key
 * item calls just that animal, a monster's drop that monster, any other food the animals that breed on it.
 */
class LureTargetsTest {
	@BeforeAll
	static void boot() {
		TestBootstrap.init();
	}

	private static List<?> monsters(Item item) {
		return LureTargets.monstersFor(new ItemStack(item));
	}

	@Test
	void monsterDropsCallTheirMonsters() {
		assertEquals(List.of(EntityTypes.CREEPER), monsters(Items.GUNPOWDER));
		assertEquals(List.of(EntityTypes.ZOMBIE, EntityTypes.HUSK, EntityTypes.DROWNED, EntityTypes.ZOMBIE_VILLAGER), monsters(Items.ROTTEN_FLESH));
		assertEquals(List.of(EntityTypes.SKELETON, EntityTypes.STRAY, EntityTypes.BOGGED), monsters(Items.ARROW));
		assertEquals(List.of(EntityTypes.SPIDER, EntityTypes.CAVE_SPIDER), monsters(Items.STRING));
		assertEquals(List.of(EntityTypes.ENDERMAN), monsters(Items.ENDER_PEARL));
		assertEquals(List.of(EntityTypes.BLAZE), monsters(Items.BLAZE_ROD));
		assertEquals(List.of(EntityTypes.MAGMA_CUBE), monsters(Items.MAGMA_CREAM));
		assertEquals(List.of(EntityTypes.PHANTOM), monsters(Items.PHANTOM_MEMBRANE));
	}

	/** "A key item always means just its animal, even if ... a monster drops it": bones, slime balls, spider eyes. */
	@Test
	void animalKeysNeverCallMonsters() {
		for (Item key : AnimalKeys.KEYS.keySet()) {
			assertTrue(monsters(key).isEmpty(), key.toString());
		}
		assertTrue(monsters(Items.BONE).isEmpty(), "skeletons are called with arrows, not bones");
		assertTrue(monsters(Items.SLIME_BALL).isEmpty());
		assertTrue(monsters(Items.SPIDER_EYE).isEmpty());
	}

	@Test
	void otherItemsCallNoMonsters() {
		for (Item item : List.of(Items.STONE, Items.CARROT, Items.BEEF, Items.EGG, Items.FEATHER)) {
			assertTrue(monsters(item).isEmpty(), item.toString());
		}
		assertTrue(LureTargets.monstersFor(ItemStack.EMPTY).isEmpty());
	}

	@Test
	void aStackCallsTheSameAsOneItem() {
		assertEquals(List.of(EntityTypes.CREEPER), LureTargets.monstersFor(new ItemStack(Items.GUNPOWDER, 64)));
	}

	/**
	 * The README's "Also called by" column: these aren't any animal's key, so they call the animals that breed on them
	 * (the vanilla food tag, which {@code Animal.isFood} reads). Horses and donkeys on golden apples are a special case in
	 * {@link LureTargets#breedsOn} and are only checked for not being keys.
	 */
	@Test
	void alsoCalledByFoodsAreNotKeysAndAreBreedingFood() {
		Map<TagKey<Item>, List<Item>> foods = Map.of(
				ItemTags.PIG_FOOD, List.of(Items.CARROT, Items.BEETROOT),
				ItemTags.RABBIT_FOOD, List.of(Items.CARROT),
				ItemTags.CHICKEN_FOOD, List.of(Items.MELON_SEEDS, Items.PUMPKIN_SEEDS, Items.BEETROOT_SEEDS, Items.PITCHER_POD),
				ItemTags.WOLF_FOOD, List.of(Items.BEEF, Items.PORKCHOP, Items.MUTTON, Items.CHICKEN, Items.RABBIT, Items.COOKED_BEEF),
				ItemTags.BEE_FOOD, List.of(Items.POPPY, Items.CORNFLOWER, Items.SUNFLOWER),
				ItemTags.FOX_FOOD, List.of(Items.GLOW_BERRIES),
				ItemTags.NAUTILUS_FOOD, List.of(Items.TROPICAL_FISH, Items.PUFFERFISH));
		foods.forEach((tag, items) -> {
			for (Item item : items) {
				ItemStack s = new ItemStack(item);
				assertTrue(AnimalKeys.animalsFor(s).isEmpty(), item + " must not be a key");
				assertTrue(s.is(tag), item + " should be in " + tag);
			}
		});
		for (Item golden : List.of(Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE)) {
			assertTrue(AnimalKeys.animalsFor(golden).isEmpty(), golden + " must not be a key");
		}
	}

	/** Dandelions are the rabbit's key, so bees aren't called by them even though bees eat them. */
	@Test
	void dandelionIsTheRabbitsEvenThoughBeesEatIt() {
		assertTrue(new ItemStack(Items.DANDELION).is(ItemTags.BEE_FOOD));
		assertEquals(List.of(EntityTypes.RABBIT), AnimalKeys.animalsFor(Items.DANDELION));
	}

	/** "wheat calls only cows (not sheep or goats)" though all three breed on it. */
	@Test
	void wheatIsTheCowsEvenThoughSheepAndGoatsEatIt() {
		ItemStack wheat = new ItemStack(Items.WHEAT);
		assertTrue(wheat.is(ItemTags.SHEEP_FOOD) && wheat.is(ItemTags.GOAT_FOOD));
		assertEquals(List.of(EntityTypes.COW), AnimalKeys.animalsFor(wheat));
	}
}

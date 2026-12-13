// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.
package dev.lures;

import dev.lures.block.Frames;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * What a lure's framed item calls (owner, 2026-12-12; from Mob Breeder 0.8.0). Animals as frames choose them (their key item, or food they eat);
 * hostile mobs by what they drop, for mob farms and traps. An animal's key item always means the animal (slime balls are
 * the frog's, spider eyes the armadillo's, bones the wolf's: so skeletons are called with arrows).
 */
public final class LureTargets {
	private LureTargets() {}

	private static final Map<Item, List<EntityType<?>>> MONSTERS = new HashMap<>();

	static {
		MONSTERS.put(Items.GUNPOWDER, List.of(EntityTypes.CREEPER));
		MONSTERS.put(Items.ROTTEN_FLESH, List.of(EntityTypes.ZOMBIE, EntityTypes.HUSK, EntityTypes.DROWNED, EntityTypes.ZOMBIE_VILLAGER));
		MONSTERS.put(Items.ARROW, List.of(EntityTypes.SKELETON, EntityTypes.STRAY, EntityTypes.BOGGED));
		MONSTERS.put(Items.STRING, List.of(EntityTypes.SPIDER, EntityTypes.CAVE_SPIDER));
		MONSTERS.put(Items.ENDER_PEARL, List.of(EntityTypes.ENDERMAN));
		MONSTERS.put(Items.BLAZE_ROD, List.of(EntityTypes.BLAZE));
		MONSTERS.put(Items.MAGMA_CREAM, List.of(EntityTypes.MAGMA_CUBE));
		MONSTERS.put(Items.PHANTOM_MEMBRANE, List.of(EntityTypes.PHANTOM));
	}

	private static final Set<EntityType<?>> LURABLE = new java.util.HashSet<>();

	static {
		MONSTERS.values().forEach(LURABLE::addAll);
	}

	/** Can a Lure ever call this (non-animal) mob? Such mobs get the lure's walk goal. */
	public static boolean isLurable(Mob m) {
		return LURABLE.contains(m.getType());
	}

	/** Horses and donkeys breed on golden food, llamas on hay bales; the rest on their vanilla food. */
	public static boolean breedsOn(Animal a, ItemStack s) {
		EntityType<?> t = a.getType();
		if (t == EntityTypes.LLAMA || t == EntityTypes.TRADER_LLAMA) {
			return s.is(Items.HAY_BLOCK);
		}
		if (a instanceof net.minecraft.world.entity.animal.equine.AbstractHorse && t != EntityTypes.CAMEL) {
			return s.is(Items.GOLDEN_CARROT) || s.is(Items.GOLDEN_APPLE) || s.is(Items.ENCHANTED_GOLDEN_APPLE);
		}
		return a.isFood(s);
	}

	/** Does this framed item call this mob? */
	public static boolean matches(Mob m, ItemStack item) {
		if (m instanceof Animal a) {
			return Frames.matches(a, item);
		}
		return monstersFor(item).contains(m.getType());
	}

	/** The hostile mobs this framed item calls: none for an animal's key item. */
	static List<EntityType<?>> monstersFor(ItemStack item) {
		return !AnimalKeys.animalsFor(item).isEmpty() ? List.of() : MONSTERS.getOrDefault(item.getItem(), List.of());
	}
}

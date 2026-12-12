// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.
package dev.lures;

import dev.lures.ai.LureGoal;
import dev.lures.block.Frames;
import dev.lures.mixin.MobAccessor;
import dev.lures.registry.ModBlocks;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Lures: posts that call animals, and hostile mobs, from a distance. Split out of Animal Breeder (owner, 2026-12-12):
 * the two work together but don't depend on each other.
 */
public final class Lures implements ModInitializer {
	public static final String MOD_ID = "lures";
	public static final Logger LOGGER = LoggerFactory.getLogger("Lures");

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ModBlocks.init();
		// Sneak + right-click a lure's head with an item frame also fits a frame (a plain click does too).
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			ItemStack stack = player.getItemInHand(hand);
			if (player.isSpectator() || !player.isSecondaryUseActive() || !stack.is(Items.ITEM_FRAME)
					|| !(level.getBlockEntity(hit.getBlockPos()) instanceof Frames.Holder)) {
				return InteractionResult.PASS;
			}
			return Frames.fit(level, hit.getBlockPos(), player, stack, hit.getDirection());
		});
		// Hitting a frame knocks the frame, not the lure.
		AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) -> {
			if (player.isSpectator()) {
				return InteractionResult.PASS;
			}
			InteractionResult r = Frames.hit(level, pos, player, direction);
			return r != null ? r : InteractionResult.PASS;
		});
		// Animals and lurable hostile mobs get the "walk to the lure" goal (each once).
		Set<Entity> withGoal = Collections.newSetFromMap(new WeakHashMap<>());
		ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
			if (entity instanceof Animal a && withGoal.add(a)) {
				((MobAccessor) a).lures$goals().addGoal(a instanceof TamableAnimal ? LureGoal.PET_PRIORITY : LureGoal.PRIORITY, new LureGoal(a));
			} else if (entity instanceof Monster m && LureTargets.isLurable(m) && withGoal.add(m)) {
				((MobAccessor) m).lures$goals().addGoal(LureGoal.MONSTER_PRIORITY, new LureGoal(m));
			}
		});
		LOGGER.info("Lures loaded");
	}
}

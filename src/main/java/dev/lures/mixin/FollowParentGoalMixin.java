// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.
package dev.lures.mixin;

import dev.lures.ai.LureGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.animal.Animal;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A young animal a lure is calling doesn't follow its parent. Vanilla's follow-parent goal claims no movement flag,
 * so it runs alongside {@link LureGoal} and keeps steering the young one back to its mother (through a Baby Gate).
 */
@Mixin(FollowParentGoal.class)
public abstract class FollowParentGoalMixin {
	@Shadow
	@Final
	private Animal animal;

	@Inject(method = {"canUse", "canContinueToUse"}, at = @At("HEAD"), cancellable = true)
	private void lures$notWhileCalled(CallbackInfoReturnable<Boolean> cir) {
		if (LureGoal.isWanted(animal)) {
			cir.setReturnValue(false);
		}
	}
}

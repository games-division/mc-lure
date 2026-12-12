// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.
package dev.lures.client;

import dev.lures.registry.ModBlocks;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public class LuresClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// 26.4: block entity renderers live in a client registry, keyed by the block entity type's id.
		Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(ModBlocks.LURE_ENTITY), (net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider<dev.lures.block.LureBlockEntity, LureRenderer.State>) LureRenderer::new);
	}
}

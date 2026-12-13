// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.
package dev.lures;

import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.core.Holder;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentInitializers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagLoader;

/**
 * Loads enough of the game for unit tests: the registries, item components (so ItemStacks can be made) and the vanilla
 * item, block and entity tags (wool, animal foods). No world.
 */
public final class TestBootstrap {
	private TestBootstrap() {}

	private static boolean done;

	public static synchronized void init() {
		if (done) {
			return;
		}
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(VanillaRegistries.createWorldLookup())
				.forEach(DataComponentInitializers.PendingComponents::apply);
		PackResources vanilla = ServerPacksSource.createVanillaPackSource().fullResources();
		try (MultiPackResourceManager rm = new MultiPackResourceManager(PackType.SERVER_DATA, List.of(vanilla))) {
			bindTags(rm, BuiltInRegistries.ITEM);
			bindTags(rm, BuiltInRegistries.BLOCK);
			bindTags(rm, BuiltInRegistries.ENTITY_TYPE);
		}
		done = true;
	}

	@SuppressWarnings("unchecked")
	private static <T> void bindTags(ResourceManager rm, Registry<T> registry) {
		var tags = TagLoader.loadTagsForRegistry(rm, registry.key(),
				(TagLoader.ElementLookup<Holder<T>>) TagLoader.ElementLookup.fromFrozenRegistry(registry));
		MappedRegistry<T> mapped = (MappedRegistry<T>) registry;
		mapped.freeze();
		mapped.prepareTagReload(new TagLoader.LoadResult<>(registry.key(), tags)).apply();
	}
}

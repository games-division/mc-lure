// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.
package dev.lures.registry;

import dev.lures.Lures;
import dev.lures.block.LureBlock;
import dev.lures.block.LureBlockEntity;
import java.util.Set;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

/** The lure block, its item and block entity, and the "Lures" creative tab. */
public final class ModBlocks {
	private ModBlocks() {}

	private static final ResourceKey<Block> LURE_KEY = ResourceKey.create(Registries.BLOCK, Lures.id("lure"));
	public static final Block LURE = Registry.register(BuiltInRegistries.BLOCK, LURE_KEY,
			new LureBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0f).sound(BlockSoundSets.WOOD).noOcclusion().setId(LURE_KEY)));
	private static final ResourceKey<Item> LURE_ITEM_KEY = ResourceKey.create(Registries.ITEM, Lures.id("lure"));
	public static final Item LURE_ITEM = Registry.register(BuiltInRegistries.ITEM, LURE_ITEM_KEY,
			new BlockItem(LURE, new Item.Properties().setId(LURE_ITEM_KEY).useBlockDescriptionPrefix()));
	public static final BlockEntityType<LureBlockEntity> LURE_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Lures.id("lure"),
			new BlockEntityType<>(LureBlockEntity::new, Set.of(LURE)));

	public static void init() {
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, ResourceKey.create(Registries.CREATIVE_MODE_TAB, Lures.id("lures")),
				FabricCreativeModeTab.builder().title(Component.translatable("itemGroup.lures")).icon(() -> new ItemStack(LURE_ITEM))
						.displayItems((params, output) -> output.accept(LURE_ITEM)).build());
	}
}

package com.example.examplemod.content;

import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

// Loader-neutral identity constants for examplemod's registered content.
// Both Fabric and NeoForge subprojects consume these to keep the two
// registry call sites in sync — same namespace, same path, same
// ResourceKey instances.
//
// MC 26.1 renamed ResourceLocation → Identifier; the API method names
// (fromNamespaceAndPath, etc.) match the rename.
public final class ExampleModIds {

    public static final String NAMESPACE = "examplemod";

    public static final Identifier EXAMPLE_BLOCK_ID = Identifier.fromNamespaceAndPath(NAMESPACE, "example_block");

    public static final ResourceKey<Block> EXAMPLE_BLOCK_KEY =
            ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, EXAMPLE_BLOCK_ID);

    public static final ResourceKey<Item> EXAMPLE_BLOCK_ITEM_KEY =
            ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, EXAMPLE_BLOCK_ID);

    private ExampleModIds() {
    }
}

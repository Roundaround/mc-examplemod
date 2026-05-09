package com.example.examplemod.fabric.content;

import com.example.examplemod.content.ExampleModIds;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

// Fabric-side block registration. Eager pattern: each block + BlockItem is
// constructed with its ResourceKey baked into the Properties (MC 26.1
// requires `Properties.setId(ResourceKey)` before block construction) and
// then handed to `Registry.register(...)` directly. Callers should invoke
// {@link #register()} once during mod init — typically from the
// @Entrypoint(MAIN) class's no-arg constructor.
public final class FabricBlocks {

    public static final Block EXAMPLE_BLOCK = new Block(
            BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)
                    .setId(ExampleModIds.EXAMPLE_BLOCK_KEY));

    public static final BlockItem EXAMPLE_BLOCK_ITEM = new BlockItem(
            EXAMPLE_BLOCK,
            new Item.Properties()
                    .setId(ExampleModIds.EXAMPLE_BLOCK_ITEM_KEY)
                    .useBlockDescriptionPrefix());

    private FabricBlocks() {
    }

    public static void register() {
        Registry.register(BuiltInRegistries.BLOCK, ExampleModIds.EXAMPLE_BLOCK_KEY, EXAMPLE_BLOCK);
        Registry.register(BuiltInRegistries.ITEM, ExampleModIds.EXAMPLE_BLOCK_ITEM_KEY, EXAMPLE_BLOCK_ITEM);
    }
}

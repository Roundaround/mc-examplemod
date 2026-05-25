package com.example.examplemod.fabric.content;

import com.example.examplemod.content.ExampleModIds;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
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

    // Vanilla's CreativeModeTabs.BUILDING_BLOCKS key is package-private,
    // so reconstruct it here. ResourceKey.create interns by registry+id,
    // so this instance is `==` to the one vanilla registered.
    private static final ResourceKey<CreativeModeTab> BUILDING_BLOCKS_TAB = ResourceKey.create(
            Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace("building_blocks"));

    public static void register() {
        Registry.register(BuiltInRegistries.BLOCK, ExampleModIds.EXAMPLE_BLOCK_KEY, EXAMPLE_BLOCK);
        Registry.register(BuiltInRegistries.ITEM, ExampleModIds.EXAMPLE_BLOCK_ITEM_KEY, EXAMPLE_BLOCK_ITEM);

        CreativeModeTabEvents.modifyOutputEvent(BUILDING_BLOCKS_TAB)
                .register(output -> output.accept(EXAMPLE_BLOCK_ITEM));
    }
}

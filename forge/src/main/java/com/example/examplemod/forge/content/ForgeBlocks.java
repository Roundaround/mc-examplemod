package com.example.examplemod.forge.content;

import com.example.examplemod.content.ExampleModIds;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

// Forge block registration — placeholder. Mirrors NeoForge's DeferredRegister
// shape but uses Forge's net.minecraftforge.* APIs (different package,
// different concrete types: RegistryObject<T> instead of DeferredBlock<T>,
// ForgeRegistries.BLOCKS as the registry handle, IEventBus from
// net.minecraftforge.eventbus.api). Doesn't compile until Forge ships an
// MC 26.1 release on `https://maven.minecraftforge.net/`; the file
// documents the intended shape so the lookup is one bytecode-rename away
// when Forge catches up.
public final class ForgeBlocks {

    private static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, ExampleModIds.NAMESPACE);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, ExampleModIds.NAMESPACE);

    public static final RegistryObject<Block> EXAMPLE_BLOCK =
            BLOCKS.register(
                    ExampleModIds.EXAMPLE_BLOCK_ID.getPath(),
                    (Supplier<Block>) () -> new Block(
                            BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)
                                    .setId(ExampleModIds.EXAMPLE_BLOCK_KEY)));

    public static final RegistryObject<net.minecraft.world.item.BlockItem> EXAMPLE_BLOCK_ITEM =
            ITEMS.register(
                    ExampleModIds.EXAMPLE_BLOCK_ID.getPath(),
                    () -> new net.minecraft.world.item.BlockItem(
                            EXAMPLE_BLOCK.get(),
                            new net.minecraft.world.item.Item.Properties()
                                    .setId(ExampleModIds.EXAMPLE_BLOCK_ITEM_KEY)
                                    .useBlockDescriptionPrefix()));

    private ForgeBlocks() {
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
    }
}

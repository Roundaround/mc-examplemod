package com.example.examplemod.forge.content;

import com.example.examplemod.content.ExampleModIds;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

// Forge-side block registration. Forge 26.1 kept the classic shape:
// DeferredRegister.create(ForgeRegistries.BLOCKS, namespace) plus
// RegistryObject<T>-returning register(name, Supplier) — it did NOT
// converge on NeoForge's DeferredBlock/DeferredItem subclasses.
//
// Bus binding DID converge in shape: DeferredRegister.register takes a
// BusGroup (reached via context.getModBusGroup() in ForgeMod), not an
// IEventBus. NeoForge's equivalent is the same shape with a different
// type name. See net/minecraftforge/registries/DeferredRegister.java:322
// in forge-26.1-62.0.9-sources.jar.
public final class ForgeBlocks {

    private static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, ExampleModIds.NAMESPACE);
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, ExampleModIds.NAMESPACE);

    public static final RegistryObject<Block> EXAMPLE_BLOCK =
            BLOCKS.register(
                    ExampleModIds.EXAMPLE_BLOCK_ID.getPath(),
                    () -> new Block(
                            BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)
                                    .setId(ExampleModIds.EXAMPLE_BLOCK_KEY)));

    public static final RegistryObject<BlockItem> EXAMPLE_BLOCK_ITEM =
            ITEMS.register(
                    ExampleModIds.EXAMPLE_BLOCK_ID.getPath(),
                    () -> new BlockItem(
                            EXAMPLE_BLOCK.get(),
                            new Item.Properties()
                                    .setId(ExampleModIds.EXAMPLE_BLOCK_ITEM_KEY)
                                    .useBlockDescriptionPrefix()));

    private ForgeBlocks() {
    }

    public static void register(BusGroup modBusGroup) {
        BLOCKS.register(modBusGroup);
        ITEMS.register(modBusGroup);
    }
}

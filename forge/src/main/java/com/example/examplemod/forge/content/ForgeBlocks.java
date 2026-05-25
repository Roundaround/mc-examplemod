package com.example.examplemod.forge.content;

import com.example.examplemod.content.ExampleModIds;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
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

    // Vanilla's CreativeModeTabs.BUILDING_BLOCKS key is package-private,
    // so reconstruct it here. ResourceKey.create interns by registry+id,
    // so this instance equals the one vanilla registered.
    private static final ResourceKey<CreativeModeTab> BUILDING_BLOCKS_TAB = ResourceKey.create(
            Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace("building_blocks"));

    private ForgeBlocks() {
    }

    public static void register(BusGroup modBusGroup) {
        BLOCKS.register(modBusGroup);
        ITEMS.register(modBusGroup);

        // Forge's BuildCreativeModeTabContentsEvent exposes a single static
        // EventBus<T> (no per-mod-bus split), so subscription is via the
        // event class's BUS field rather than modBusGroup. The event fires
        // once per tab; filter by tab key and insert EXAMPLE_BLOCK_ITEM.
        BuildCreativeModeTabContentsEvent.BUS.addListener(event -> {
            if (BUILDING_BLOCKS_TAB.equals(event.getTabKey())) {
                event.accept(EXAMPLE_BLOCK_ITEM.get());
            }
        });
    }
}

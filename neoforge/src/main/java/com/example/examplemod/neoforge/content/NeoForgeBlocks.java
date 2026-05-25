package com.example.examplemod.neoforge.content;

import com.example.examplemod.content.ExampleModIds;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

// NeoForge-side block registration. Deferred pattern: NeoForge requires
// registry entries to land during a specific point in the mod-bus lifecycle
// (the RegisterEvent fan-out), so we hand a {@link DeferredRegister} a
// supplier and let NeoForge call it back at the right moment instead of
// constructing blocks at class-init time the way Fabric does.
//
// {@link #register(IEventBus)} attaches both DeferredRegister instances to
// the consumer's mod bus; NeoForgeMod's constructor invokes it once.
public final class NeoForgeBlocks {

    private static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(ExampleModIds.NAMESPACE);
    private static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(ExampleModIds.NAMESPACE);

    public static final DeferredBlock<Block> EXAMPLE_BLOCK =
            BLOCKS.registerSimpleBlock(
                    ExampleModIds.EXAMPLE_BLOCK_ID.getPath(),
                    () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE));

    public static final DeferredItem<?> EXAMPLE_BLOCK_ITEM =
            ITEMS.registerSimpleBlockItem(EXAMPLE_BLOCK);

    // Vanilla's CreativeModeTabs.BUILDING_BLOCKS key is package-private,
    // so reconstruct it here. ResourceKey.create interns by registry+id,
    // so this instance equals the one vanilla registered.
    private static final ResourceKey<CreativeModeTab> BUILDING_BLOCKS_TAB = ResourceKey.create(
            Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace("building_blocks"));

    private NeoForgeBlocks() {
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);

        // BuildCreativeModeTabContentsEvent is an IModBusEvent — it fires
        // once per tab during populate, so the listener filters by tab key
        // and inserts EXAMPLE_BLOCK_ITEM into the Building Blocks tab.
        modBus.addListener(BuildCreativeModeTabContentsEvent.class, event -> {
            if (BUILDING_BLOCKS_TAB.equals(event.getTabKey())) {
                event.accept(EXAMPLE_BLOCK_ITEM.get());
            }
        });
    }
}

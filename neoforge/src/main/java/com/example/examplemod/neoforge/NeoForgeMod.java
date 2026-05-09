package com.example.examplemod.neoforge;

import com.example.examplemod.neoforge.content.NeoForgeBlocks;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

// NeoForge 26.1+ entry point. Discovered by FML via neoforge.mods.toml at
// runtime; the constructor runs at mod load. The two-arg shape
// (IEventBus, ModContainer) is the canonical NeoForge 26.1+ signature.
@Mod("examplemod")
public final class NeoForgeMod {
    public NeoForgeMod(IEventBus modBus, ModContainer container) {
        // Bind DeferredRegister.Blocks + Items to the mod bus. NeoForge
        // fires their RegisterEvents during the mod-bus lifecycle; the
        // suppliers passed to NeoForgeBlocks's `BLOCKS.registerSimpleBlock`
        // / `ITEMS.registerSimpleBlockItem` calls are invoked then, so the
        // block + BlockItem instances aren't constructed until after FML
        // has assigned each one its ResourceKey via the Properties.setId
        // hook. This is the canonical NeoForge registration pattern.
        NeoForgeBlocks.register(modBus);

        // Subscribing FMLClientSetupEvent on the mod bus is the typical
        // "client-side ready" hook; the body is empty here because the
        // scaffold has no client setup work — it just demonstrates the
        // wiring path.
        modBus.addListener(FMLClientSetupEvent.class, event -> {
        });
    }
}

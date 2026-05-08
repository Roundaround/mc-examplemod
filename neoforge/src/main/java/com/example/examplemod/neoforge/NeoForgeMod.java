package com.example.examplemod.neoforge;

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
        // Real init goes here. Subscribing FMLClientSetupEvent on the mod bus
        // is the typical "client-side ready" hook; doing nothing inside the
        // listener so the scaffold just exercises the wiring.
        modBus.addListener(FMLClientSetupEvent.class, event -> {
        });
    }
}

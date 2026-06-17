package com.example.examplemod.neoforge;

import com.example.examplemod.client.ExampleKeyBindings;
import com.example.examplemod.client.ExampleModConfigScreen;
import com.example.examplemod.client.ExampleScreenOverlay;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

// Client-only NeoForge wiring, invoked from NeoForgeMod's constructor ONLY behind a
// `FMLEnvironment.getDist() == Dist.CLIENT` gate.
//
// This MUST be a separate class — an `if (Dist.CLIENT) { ... }` block inside the @Mod
// constructor is NOT enough. The config-screen factory lambda below implements
// IConfigScreenFactory.createScreen(ModContainer, Screen) -> Screen, so javac emits a
// synthetic method whose descriptor carries net.minecraft.client.gui.screens.Screen. On a
// dedicated server that class is stripped, and FML constructs the mod by reflecting the
// @Mod class's constructors (Class.getConstructors), which links the class and resolves
// every referenced type — including that Screen in the synthetic method's descriptor —
// crashing with NoClassDefFoundError at mod construction. An inline runtime gate can't help
// because the synthetic method still lives on the @Mod class. Moving the lambda into a class
// that only loads on the client (this one) is the fix.
public final class NeoForgeClient {
    private NeoForgeClient() {
    }

    public static void init(IEventBus modBus, ModContainer container) {
        // "Client-side ready" hook; empty bodies in the scaffold just demonstrate the wiring.
        modBus.addListener(FMLClientSetupEvent.class, event -> {
            ExampleKeyBindings.register();
            ExampleScreenOverlay.register();
        });

        // Wire the config screen into the mods-list config button. NeoForge looks up
        // IConfigScreenFactory via the ModContainer extension-point registry; the lambda
        // matches the SAM (modContainer, parent) -> Screen.
        container.registerExtensionPoint(IConfigScreenFactory.class,
                (modContainer, parent) -> new ExampleModConfigScreen(parent));
    }
}

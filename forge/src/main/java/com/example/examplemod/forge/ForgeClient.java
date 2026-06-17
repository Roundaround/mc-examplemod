package com.example.examplemod.forge;

import com.example.examplemod.client.ExampleKeyBindings;
import com.example.examplemod.client.ExampleModConfigScreen;
import com.example.examplemod.client.ExampleScreenOverlay;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

// Client-only Forge wiring, invoked from ForgeMod's constructor ONLY behind a
// `FMLEnvironment.dist.isClient()` gate.
//
// This MUST be a separate class — see NeoForgeClient for the full reasoning. Forge's variant
// of the crash: the config-screen factory's inner lambda (mc, parent) -> new ...Screen(parent)
// has BOTH net.minecraft.client.Minecraft and net.minecraft.client.gui.screens.Screen in its
// synthetic-method descriptor, both stripped on a dedicated server. FML linking the @Mod class
// to reflect its constructor would resolve them and crash at mod construction.
public final class ForgeClient {
    private ForgeClient() {
    }

    public static void init(FMLJavaModLoadingContext context) {
        // "Client-side ready" hook; empty bodies in the scaffold just demonstrate the wiring.
        FMLClientSetupEvent.getBus(context.getModBusGroup())
                .addListener(event -> {
                    ExampleKeyBindings.register();
                    ExampleScreenOverlay.register();
                });

        // Wire the config screen into the mods-list config button. Forge's
        // registerExtensionPoint(Class, Supplier<T>) instantiates the extension lazily.
        context.getContainer().registerExtensionPoint(
                ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory(
                        (mc, parent) -> new ExampleModConfigScreen(parent)));
    }
}

package com.example.examplemod.forge;

import com.example.examplemod.client.ExampleKeyBindings;
import com.example.examplemod.client.ExampleModConfigScreen;
import com.example.examplemod.client.ExampleScreenOverlay;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

// Separate class (not an inline Dist gate in the @Mod ctor) so the dedicated server never
// links the config-factory lambda's stripped Minecraft/Screen types.
public final class ForgeClient {
    private ForgeClient() {
    }

    public static void init(FMLJavaModLoadingContext context) {
        FMLClientSetupEvent.getBus(context.getModBusGroup())
                .addListener(event -> {
                    ExampleKeyBindings.register();
                    ExampleScreenOverlay.register();
                });

        context.getContainer().registerExtensionPoint(
                ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory(
                        (mc, parent) -> new ExampleModConfigScreen(parent)));
    }
}

package com.example.examplemod.neoforge;

import com.example.examplemod.client.ExampleKeyBindings;
import com.example.examplemod.client.ExampleModConfigScreen;
import com.example.examplemod.client.ExampleScreenOverlay;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

// Separate class (not an inline Dist gate in the @Mod ctor) so the dedicated server never
// links the config-factory lambda's stripped Screen type.
public final class NeoForgeClient {
    private NeoForgeClient() {
    }

    public static void init(IEventBus modBus, ModContainer container) {
        modBus.addListener(FMLClientSetupEvent.class, event -> {
            ExampleKeyBindings.register();
            ExampleScreenOverlay.register();
        });

        container.registerExtensionPoint(IConfigScreenFactory.class,
                (modContainer, parent) -> new ExampleModConfigScreen(parent));
    }
}

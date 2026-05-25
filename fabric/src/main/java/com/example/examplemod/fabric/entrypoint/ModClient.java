package com.example.examplemod.fabric.entrypoint;

import com.example.examplemod.client.ExampleKeyBindings;
import com.example.examplemod.client.ExampleScreenOverlay;
import me.roundaround.allay.api.Entrypoint;
import net.fabricmc.api.ClientModInitializer;

@Entrypoint(Entrypoint.CLIENT)
public final class ModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ExampleKeyBindings.register();
        ExampleScreenOverlay.register();
    }
}

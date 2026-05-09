package com.example.examplemod.fabric.entrypoint;

import me.roundaround.allay.api.Entrypoint;
import net.fabricmc.api.ClientModInitializer;

// @Entrypoint(CLIENT) → fabric.mod.json's `entrypoints.client` array.
// Fabric Loader casts to ClientModInitializer; init logic lives in
// onInitializeClient().
@Entrypoint(Entrypoint.CLIENT)
public final class ModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
    }
}

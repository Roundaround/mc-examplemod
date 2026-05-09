package com.example.examplemod.fabric.entrypoint;

import me.roundaround.allay.api.Entrypoint;
import net.fabricmc.api.DedicatedServerModInitializer;

// @Entrypoint(SERVER) → fabric.mod.json's `entrypoints.server` array.
// Fabric Loader casts to DedicatedServerModInitializer; this entrypoint
// only fires on a dedicated server (not the integrated one inside the
// client), so it's the right slot for headless-only init like CLI flag
// parsing or dedicated-server-specific watchdog setup.
@Entrypoint(Entrypoint.SERVER)
public final class ModServer implements DedicatedServerModInitializer {
    @Override
    public void onInitializeServer() {
    }
}

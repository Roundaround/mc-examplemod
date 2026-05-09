package com.example.examplemod.fabric.entrypoint;

import me.roundaround.allay.api.Entrypoint;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;

// @Entrypoint(PRE_LAUNCH) → fabric.mod.json's `entrypoints.preLaunch` array.
// Fabric Loader casts to PreLaunchEntrypoint; the slot fires before any
// `main` / `client` entrypoints, so it's the right place for setup that
// other mods' init might depend on. NeoForge / Forge don't have an analog.
@Entrypoint(Entrypoint.PRE_LAUNCH)
public final class ModPreLaunch implements PreLaunchEntrypoint {
    @Override
    public void onPreLaunch() {
    }
}

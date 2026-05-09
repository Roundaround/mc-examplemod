package com.example.examplemod.fabric.entrypoint;

import me.roundaround.allay.api.Entrypoint;

// PRE_LAUNCH runs before the loader bootstraps; useful for setup that has to
// happen before any other mod's entry runs. Fabric/Quilt-only — NeoForge/Forge
// don't have an analog in their lifecycle.
@Entrypoint(Entrypoint.PRE_LAUNCH)
public final class ModPreLaunch {
    public ModPreLaunch() {
    }
}

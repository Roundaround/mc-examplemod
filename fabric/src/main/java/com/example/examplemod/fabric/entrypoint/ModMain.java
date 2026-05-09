package com.example.examplemod.entrypoint;

import me.roundaround.allay.api.Entrypoint;

// @Entrypoint(MAIN) — picked up by Allay's bytecode scan and emitted into
// fabric.mod.json's `entrypoints.main` array. NeoForge / Forge ignore the
// entrypoint registry (they discover mods through @Mod-annotated classes
// at runtime); see neoforge/ and forge/ subprojects for those.
@Entrypoint(Entrypoint.MAIN)
public final class ModMain {
    public ModMain() {
        // Real init lives here. The no-arg constructor is the contract.
    }
}

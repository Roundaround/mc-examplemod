package com.example.examplemod.fabric.entrypoint;

import com.example.examplemod.fabric.content.FabricBlocks;
import me.roundaround.allay.api.Entrypoint;

// @Entrypoint(MAIN) — picked up by Allay's bytecode scan and emitted into
// fabric.mod.json's `entrypoints.main` array. The no-arg constructor body is
// the init contract Allay's annotation API uses on Fabric / Quilt; FML
// loaders (NeoForge / Forge) use @Mod-annotated classes instead and ignore
// this entry, so all four entrypoint classes live in the fabric/ subproject.
@Entrypoint(Entrypoint.MAIN)
public final class ModMain {
    public ModMain() {
        // Block + BlockItem registration runs eagerly in Fabric mod init.
        // The static fields on FabricBlocks are constructed when the class
        // is first loaded; calling register() pushes them into the global
        // registries.
        FabricBlocks.register();
    }
}

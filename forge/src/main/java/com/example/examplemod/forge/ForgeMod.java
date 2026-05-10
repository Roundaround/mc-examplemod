package com.example.examplemod.forge;

import com.example.examplemod.forge.content.ForgeBlocks;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

// Forge entry point. Mirrors neoforge/'s NeoForgeMod with the older Forge
// idiom: the @Mod constructor takes no args (or an FMLJavaModLoadingContext
// in some Forge versions); mod-bus access goes through the static
// FMLJavaModLoadingContext.get().getModEventBus() lookup, then deferred
// registry binding mirrors the NeoForge flow.
//
// Allay's @Mod-as-MAIN auto-recognition treats this class the same way it
// treats NeoForgeMod: the bytecode scanner reads the annotation (via the
// Forge-specific net.minecraftforge.fml.common.Mod descriptor), folds the
// class FQN into the `main` entrypoint bucket, and the TOML patcher
// validates the value matches mod_id at build time.
//
// As of this scaffold Forge has no published release for MC 26.1 (see
// forge/gradle.properties), so this file does not compile against an
// existing artifact — it documents the intended shape for when Forge
// catches up. The exact constructor signature + mod-bus access pattern
// may need a small adjustment once Forge 26.1's API surface is verified.
@Mod("examplemod")
public final class ForgeMod {
    public ForgeMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ForgeBlocks.register(modBus);
    }
}

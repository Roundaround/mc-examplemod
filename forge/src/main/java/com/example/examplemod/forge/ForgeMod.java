package com.example.examplemod.forge;

import com.example.examplemod.forge.content.ForgeBlocks;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

// Forge entry point. PLACEHOLDER — does not compile against Forge 26.1
// (latest 26.1-62.0.9). The imports below reference Forge's pre-26.1
// API (`net.minecraftforge.eventbus.api.IEventBus`,
// `FMLJavaModLoadingContext.get().getModEventBus()`); 26.1 dropped both
// in favor of the same `(IEventBus modBus, ModContainer container)`
// constructor shape NeoForge uses — this class needs a rewrite as a
// near-mirror of NeoForgeMod, against the actual 26.1 packages. See
// the "Forge bring-up" section in examplemod/README.md for the full
// inventory.
//
// Allay's @Mod-as-MAIN auto-recognition will treat the rewritten class
// the same way it treats NeoForgeMod: the bytecode scanner reads the
// annotation via the Forge-specific net.minecraftforge.fml.common.Mod
// descriptor, folds the class FQN into the `main` entrypoint bucket,
// and the TOML patcher validates the value matches mod_id at build
// time. (None of that runs while compileJava fails, of course.)
@Mod("examplemod")
public final class ForgeMod {
    public ForgeMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ForgeBlocks.register(modBus);
    }
}

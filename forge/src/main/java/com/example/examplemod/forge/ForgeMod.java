package com.example.examplemod.forge;

import net.minecraftforge.fml.common.Mod;

// Forge entry point. Mirrors neoforge/'s NeoForgeMod, minus the
// IEventBus / ModContainer constructor args until Forge 26.1 ships and the
// constructor signature is verified end-to-end. As of this scaffold Forge
// has no published release for MC 26.1 (see forge/gradle.properties), so
// this file does not compile against an existing artifact — it documents
// the intended shape for when Forge catches up.
@Mod("examplemod")
public final class ForgeMod {
    public ForgeMod() {
    }
}

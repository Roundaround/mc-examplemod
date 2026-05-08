package com.example.examplemod.mixin;

import me.roundaround.allay.api.MixinEnv;
import org.spongepowered.asm.mixin.Mixin;

// @Mixin + @MixinEnv(CLIENT) — Allay's scanner sees the explicit override
// and emits this under the "client" array of the generated .mixins.json
// regardless of what the target's own @Environment marker says. Without the
// override, the scanner would walk the target's loader-side environment
// markers (Phase 8b — game-class scanning, deferred); the override path is
// the simplest way to pin a mixin to a side.
@Mixin(com.example.examplemod.placeholder.GameClientHud.class)
@MixinEnv(MixinEnv.Env.CLIENT)
public abstract class ClientHudMixin {
}

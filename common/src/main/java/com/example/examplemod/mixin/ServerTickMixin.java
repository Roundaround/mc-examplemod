package com.example.examplemod.mixin;

import me.roundaround.allay.api.MixinEnv;
import org.spongepowered.asm.mixin.Mixin;

// Server-side counterpart to ClientHudMixin — exercises the @MixinEnv(SERVER)
// path for Allay's scanner.
@Mixin(com.example.examplemod.placeholder.GameServer.class)
@MixinEnv(MixinEnv.Env.SERVER)
public abstract class ServerTickMixin {
}

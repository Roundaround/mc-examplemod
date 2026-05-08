package com.example.examplemod.mixin;

import com.example.examplemod.Mountable;
import org.spongepowered.asm.mixin.Mixin;

// @Mixin targeting GameEntity AND `implements Mountable` — Allay's
// updateInterfaceInjections task resolves Mountable as injected into
// GameEntity because both sides of the contract appear together.
@Mixin(com.example.examplemod.placeholder.GameEntity.class)
public abstract class EntityMixin implements Mountable {
    private boolean mounted = false;

    @Override
    public void mount() {
        this.mounted = true;
    }

    @Override
    public boolean isMounted() {
        return this.mounted;
    }
}

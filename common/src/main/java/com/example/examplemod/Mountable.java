package com.example.examplemod;

import me.roundaround.allay.api.InjectedInterface;

// @InjectedInterface — Allay's updateInterfaceInjections task scans this file
// + every @Mixin that declares `implements Mountable` and writes the
// resulting target → interfaces map into the source mod manifest.
@InjectedInterface
public interface Mountable {
    void mount();

    boolean isMounted();
}

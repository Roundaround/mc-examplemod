package com.example.examplemod.fabric.entrypoint;

import com.example.examplemod.config.ExampleModConfig;
import com.example.examplemod.fabric.content.FabricBlocks;
import com.example.examplemod.network.ExampleNetworking;
import com.example.examplemod.platform.PlatformBanner;
import com.example.examplemod.resource.ExampleResourcePacks;
import me.roundaround.allay.api.Entrypoint;
import net.fabricmc.api.ModInitializer;

// @Entrypoint(MAIN) — picked up by Allay's bytecode scan and emitted into
// fabric.mod.json's `entrypoints.main` array. Fabric Loader resolves each
// entrypoint by reading the FQN out of the manifest, instantiating the
// class via its public no-arg constructor, AND THEN casting the instance
// to the expected interface type before invoking the interface method.
// `main` expects ModInitializer + onInitialize(); a class that doesn't
// implement the interface throws ClassCastException at lookup time.
//
// Allay's @Entrypoint annotation only handles the manifest emission; the
// loader-side interface contract is the consumer's responsibility. The
// other three lifecycle classes in this package follow the same pattern
// with their own interfaces.
@Entrypoint(Entrypoint.MAIN)
public final class ModMain implements ModInitializer {
    @Override
    public void onInitialize() {
        // EX-002: SPI dispatch happens inside common-side PlatformBanner.
        // The active loader's META-INF/services entry routes to the right
        // IPlatformHelper impl with no loader-specific symbol on the
        // common side and no per-loader gate in the call path.
        PlatformBanner.logActivePlatform();
        ExampleModConfig.INSTANCE.init();
        FabricBlocks.register();
        ExampleResourcePacks.register();
        ExampleNetworking.register();
    }
}

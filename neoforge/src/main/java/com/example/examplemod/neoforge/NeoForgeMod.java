package com.example.examplemod.neoforge;

import com.example.examplemod.client.ExampleKeyBindings;
import com.example.examplemod.client.ExampleModConfigScreen;
import com.example.examplemod.client.ExampleScreenOverlay;
import com.example.examplemod.config.ExampleModConfig;
import com.example.examplemod.neoforge.content.NeoForgeBlocks;
import com.example.examplemod.network.ExampleNetworking;
import com.example.examplemod.platform.PlatformBanner;
import com.example.examplemod.resource.ExampleResourcePacks;
import me.roundaround.trove.neoforge.TroveNeoForge;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

// NeoForge 26.1+ entry point. FML discovers it by class-scanning for
// @Mod at runtime; the constructor runs at mod load. The two-arg shape
// (IEventBus, ModContainer) is the canonical NeoForge 26.1+ signature.
//
// Allay's bytecode scanner picks up the @Mod annotation at build time and
// folds the class FQN into the `main` entrypoint reporting (so
// processAnnotations counts it the same way a Fabric @Entrypoint(MAIN)
// would), and the TOML manifest patcher validates that exactly one @Mod
// class exists with a value matching the configured mod_id ("examplemod"
// here). Writing @Entrypoint(MAIN) on this class is allowed but redundant.
@Mod("examplemod")
public final class NeoForgeMod {
    public NeoForgeMod(IEventBus modBus, ModContainer container) {
        // EX-002: SPI dispatch happens inside common-side PlatformBanner.
        PlatformBanner.logActivePlatform();
        // Trove no longer self-registers as a @Mod on NeoForge — the
        // consumer drives the bootstrap explicitly. After Allay relocates
        // me.roundaround.trove.neoforge → com.example.examplemod.trove
        // .neoforge in the shadow JAR, this call still resolves because
        // the import + symbol rewrite ride together.
        TroveNeoForge.bootstrap(modBus, container);
        ExampleModConfig.INSTANCE.init();
        ExampleResourcePacks.register();
        ExampleNetworking.register();
        // Bind DeferredRegister.Blocks + Items to the mod bus. NeoForge
        // fires their RegisterEvents during the mod-bus lifecycle; the
        // suppliers passed to NeoForgeBlocks's `BLOCKS.registerSimpleBlock`
        // / `ITEMS.registerSimpleBlockItem` calls are invoked then, so the
        // block + BlockItem instances aren't constructed until after FML
        // has assigned each one its ResourceKey via the Properties.setId
        // hook. This is the canonical NeoForge registration pattern.
        NeoForgeBlocks.register(modBus);

        // Subscribing FMLClientSetupEvent on the mod bus is the typical
        // "client-side ready" hook; the body is empty here because the
        // scaffold has no client setup work — it just demonstrates the
        // wiring path.
        modBus.addListener(FMLClientSetupEvent.class, event -> {
            ExampleKeyBindings.register();
            ExampleScreenOverlay.register();
        });

        // Wire the config screen into the mods-list config button.
        // NeoForge looks up IConfigScreenFactory via ModContainer's
        // extension-point registry; the lambda matches the SAM
        // (modContainer, parent) -> Screen.
        container.registerExtensionPoint(IConfigScreenFactory.class,
                (modContainer, parent) -> new ExampleModConfigScreen(parent));
    }
}

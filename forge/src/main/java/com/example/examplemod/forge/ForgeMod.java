package com.example.examplemod.forge;

import com.example.examplemod.client.ExampleKeyBindings;
import com.example.examplemod.client.ExampleModConfigScreen;
import com.example.examplemod.client.ExampleScreenOverlay;
import com.example.examplemod.config.ExampleModConfig;
import com.example.examplemod.forge.content.ForgeBlocks;
import com.example.examplemod.network.ExampleNetworking;
import com.example.examplemod.resource.ExampleResourcePacks;
import me.roundaround.trove.forge.TroveForge;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

// Forge 26.1+ entry point. Discovered by FML via META-INF/mods.toml; the
// constructor runs at mod load.
//
// Constructor shape per FMLModContainer.constructMod in javafmllanguage
// 26.1-62.0.9: the loader resolves either `(FMLJavaModLoadingContext)`
// or `()`. This is the major shape difference from NeoForge — Forge did
// NOT converge on NeoForge's `(IEventBus, ModContainer)` two-arg form;
// instead, the mod's bus group is reached through the context object via
// `context.getModBusGroup()` and event subscription happens through the
// per-event-type static `BUS` fields (or `Event.getBus(busGroup)` for
// events scoped to the mod bus, like FMLClientSetupEvent).
//
// Allay's bytecode scanner picks up the @Mod annotation at build time and
// folds the class FQN into the `main` entrypoint reporting (same as the
// NeoForge @Mod handling). The TOML manifest patcher validates that
// exactly one @Mod class exists with value matching the configured mod_id
// ("examplemod" here).
@Mod("examplemod")
public final class ForgeMod {
    public ForgeMod(FMLJavaModLoadingContext context) {
        // Trove no longer self-registers as a @Mod on Forge — the consumer
        // drives the bootstrap explicitly. After Allay relocates the
        // me.roundaround.trove.forge symbols into the consumer's package,
        // this call still resolves because the import + symbol rewrite
        // ride together.
        TroveForge.bootstrap(context);
        ExampleModConfig.INSTANCE.init();
        ExampleResourcePacks.register();
        ExampleNetworking.register();
        // DeferredRegister.register(BusGroup) listens to RegisterEvent on
        // the mod bus group, dispatching the registered suppliers when
        // FML fires it during mod load. Same pattern as NeoForge, just
        // BusGroup-keyed instead of IEventBus-keyed.
        ForgeBlocks.register(context.getModBusGroup());

        // Subscribing FMLClientSetupEvent on the mod bus is the typical
        // "client-side ready" hook; the body is empty because the
        // scaffold has no client setup work — it just demonstrates wiring.
        FMLClientSetupEvent.getBus(context.getModBusGroup())
                .addListener(event -> {
                    ExampleKeyBindings.register();
                    ExampleScreenOverlay.register();
                });

        // Wire the config screen into the mods-list config button.
        // Forge looks up ConfigScreenHandler.ConfigScreenFactory via
        // ModContainer's extension-point registry. The Supplier shape
        // (vs NeoForge's direct lambda) is Forge's `registerExtensionPoint(
        // Class, Supplier<T>)` requirement — extension instances are
        // instantiated lazily.
        context.getContainer().registerExtensionPoint(
                ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory(
                        (mc, parent) -> new ExampleModConfigScreen(parent)));
    }
}

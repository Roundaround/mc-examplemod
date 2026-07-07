package com.example.examplemod.datagen;

import java.util.concurrent.CompletableFuture;
import me.roundaround.allay.api.DataGen;
import me.roundaround.trove.datagen.AllayDataGenerator;
import me.roundaround.trove.datagen.ModOutput;
import me.roundaround.trove.datagen.Pack;
import me.roundaround.trove.datagen.provider.AllayLanguageProvider;
import net.minecraft.core.HolderLookup;

/**
 * examplemod's {@code @DataGen} provider — the integration example's exercise of
 * Allay's loader-neutral data-generation feature (backed by the trove-datagen
 * library, bundled via {@code libBundle}).
 *
 * <p>Allay's build-time bytecode scan records this class in
 * {@code ScanResult#datagenProviders} (it is NEVER emitted into the runtime mod
 * manifest). The {@code runData} task then forks a JVM that bootstraps the
 * vanilla game with NO loader, hands the discovered provider to trove-datagen's
 * {@code DatagenLauncher}, which constructs it via its public no-arg constructor
 * and calls {@link #onInitializeDataGenerator(Pack)}.
 *
 * <p>This registers a single {@link AllayLanguageProvider} subclass that emits
 * examplemod's full English (US) translation set into
 * {@code assets/examplemod/lang/en_us.json}. It is the source of truth for that
 * file: the previously hand-written {@code en_us.json} was deleted so datagen
 * owns it. Running {@code :fabric:runData} regenerates a byte-stable file whose
 * keys/values match the original exactly.
 */
@DataGen
public final class ExampleDataGenerator implements AllayDataGenerator {

    @Override
    public void onInitializeDataGenerator(Pack pack) {
        // RegistryFactory overload: the language provider needs the registry
        // lookup future even though it doesn't read any registries here.
        pack.addProvider((ModOutput output, CompletableFuture<HolderLookup.Provider> registries) ->
                new ExampleLanguageProvider(output, registries));
    }

    /**
     * English (US) language provider. Reproduces every key/value examplemod
     * previously shipped in its hand-written {@code en_us.json}: the example
     * block, the built-in resource-pack metadata, the config-screen + widget
     * labels, and the keybinding entries.
     */
    private static final class ExampleLanguageProvider extends AllayLanguageProvider {

        private ExampleLanguageProvider(
                ModOutput output, CompletableFuture<HolderLookup.Provider> registries) {
            super(output, "en_us", registries);
        }

        @Override
        public void generateTranslations(HolderLookup.Provider registries, TranslationBuilder builder) {
            builder.add("block.examplemod.example_block", "Example Block");

            builder.add("resourcePack.examplemod.diamond_blocks.name", "Example: Diamond Block override");
            builder.add(
                    "resourcePack.examplemod.diamond_blocks.description",
                    "Built-in pack demo (Trove). Repaints examplemod:example_block with the diamond texture.");

            builder.add("examplemod.config.title", "Example Mod — Settings");

            builder.add("examplemod.modEnabled.label", "Enable mod");
            builder.add("examplemod.limits.title", "Limits");
            builder.add("examplemod.limits.maxEntities.label", "Max entities");
            builder.add("examplemod.defaults.title", "Defaults");
            builder.add("examplemod.defaults.gameType.label", "Default game mode");
            builder.add("examplemod.hud.title", "HUD");
            builder.add("examplemod.hud.offset.label", "HUD offset");
            builder.add("examplemod.hud.offset.title", "HUD offset");
            builder.add("examplemod.hud.color.label", "HUD color");

            builder.add("key.categories.examplemod", "Example Mod");
            builder.add("key.examplemod.ping", "Send Ping");
            builder.add("examplemod.ping.button", "Ping");
        }
    }
}

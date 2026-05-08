package com.example.examplemod.fabric;

import com.example.examplemod.client.ExampleModConfigScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.roundaround.allay.api.Entrypoint;

// @Entrypoint(MOD_MENU) — picked up by Allay's bytecode scan and emitted as
// the `entrypoints.modmenu` array in the generated fabric.mod.json. ModMenu
// reads that entry at runtime, instantiates the class, and uses the returned
// ConfigScreenFactory to open the consumer's config screen from its mod-list
// gear icon. NeoForge / Forge have native config-screen-registration APIs
// that don't go through this entrypoint; their counterparts (when wired)
// live in their own per-loader source trees.
@Entrypoint(Entrypoint.MOD_MENU)
public final class ModMenuIntegration implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return ExampleModConfigScreen::new;
    }
}

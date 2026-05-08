package com.example.examplemod.client;

import com.example.examplemod.config.ExampleModConfig;
import me.roundaround.trove.client.gui.screen.ConfigScreen;
import net.minecraft.client.gui.screens.Screen;

// Thin wrapper around Trove's ConfigScreen that pre-binds the consumer's
// modId and ModConfig instance. The screen renders one ConfigListWidget
// entry per registered ConfigOption — toggle, slider, enum cycle, position
// editor — automatically driven from ExampleModConfig's option registrations.
public final class ExampleModConfigScreen extends ConfigScreen {
    public ExampleModConfigScreen(Screen parent) {
        super(parent, "examplemod", ExampleModConfig.INSTANCE);
    }
}

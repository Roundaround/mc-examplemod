package com.example.examplemod.client;

import com.example.examplemod.config.ExampleModConfig;
import me.roundaround.trove.client.gui.screen.ConfigScreen;
import me.roundaround.trove.client.gui.widget.config.ControlRegistry;
import me.roundaround.trove.client.gui.widget.config.SubScreenControl;
import me.roundaround.trove.config.option.PositionConfigOption;
import net.minecraft.client.gui.screens.Screen;

// Thin wrapper around Trove's ConfigScreen that pre-binds the consumer's
// modId and ModConfig instance. The screen renders one ConfigListWidget
// entry per registered ConfigOption — toggle, slider, enum cycle, position
// editor — automatically driven from ExampleModConfig's option registrations.
public final class ExampleModConfigScreen extends ConfigScreen {
    static {
        // Trove's ControlRegistry ships default factories for Boolean / String /
        // Int / Float / a few enums, but not PositionConfigOption — opening the
        // screen without this registration panics on the hudOffset row. Mock it
        // with a class-keyed factory that hands every PositionConfigOption the
        // same sub-screen editor.
        try {
            ControlRegistry.register(
                    PositionConfigOption.class,
                    (client, option, width, height) -> new SubScreenControl<>(
                            client,
                            option,
                            width,
                            height,
                            SubScreenControl.getValueDisplayMessageFactory(),
                            HudOffsetEditScreen.factory()
                    )
            );
        } catch (ControlRegistry.RegistrationException ignored) {
            // already registered (e.g. class reloaded) — mock, safe to swallow
        }
    }

    public ExampleModConfigScreen(Screen parent) {
        super(parent, "examplemod", ExampleModConfig.INSTANCE);
    }
}

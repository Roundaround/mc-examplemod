package com.example.examplemod.config;

import me.roundaround.trove.config.ConfigPath;
import me.roundaround.trove.config.manage.ModConfigImpl;
import me.roundaround.trove.config.manage.store.GameScopedFileStore;
import me.roundaround.trove.config.option.BooleanConfigOption;
import me.roundaround.trove.config.option.EnumConfigOption;
import me.roundaround.trove.config.option.IntConfigOption;
import me.roundaround.trove.config.option.PositionConfigOption;
import me.roundaround.trove.config.value.GameMode;

import java.util.List;

// Demo ModConfig consumer (Trove SPEC §5.3). Extends ModConfigImpl for the
// option registry and mixes in GameScopedFileStore so the config persists
// to {gameDir}/config/examplemod.toml.
//
// Source-side imports reference the un-relocated `me.roundaround.trove.*`
// FQNs because Allay puts the published library JARs on `compileOnly`;
// shadowJar then rewrites every reference to `com.example.examplemod.trove.*`
// at JAR-assembly time. The bundled JAR therefore carries no
// `me.roundaround.trove.*` symbols, satisfying SPEC §6.5 coexistence.
public final class ExampleModConfig extends ModConfigImpl implements GameScopedFileStore {

    public static final ExampleModConfig INSTANCE = new ExampleModConfig();

    public final BooleanConfigOption modEnabled;
    public final IntConfigOption maxEntities;
    public final EnumConfigOption<GameMode> defaultGameMode;
    public final PositionConfigOption hudOffset;

    private ExampleModConfig() {
        super("examplemod");

        this.modEnabled = BooleanConfigOption.builder(ConfigPath.of("modEnabled"))
                .setDefaultValue(true)
                .build();

        this.maxEntities = IntConfigOption.builder(ConfigPath.of("limits", "maxEntities"))
                .setDefaultValue(256)
                .setMinValue(1)
                .setMaxValue(4096)
                .build();

        this.defaultGameMode = EnumConfigOption.builder(
                        ConfigPath.of("defaults", "gameMode"),
                        List.of(GameMode.values()))
                .setDefaultValue(GameMode.SURVIVAL)
                .build();

        this.hudOffset = PositionConfigOption.builder(ConfigPath.of("hud", "offset"))
                .build();
    }

    @Override
    protected void registerOptions() {
        register(this.modEnabled);
        register(this.maxEntities);
        register(this.defaultGameMode);
        register(this.hudOffset);
    }
}

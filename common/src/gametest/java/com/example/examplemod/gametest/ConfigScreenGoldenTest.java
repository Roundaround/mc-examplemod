package com.example.examplemod.gametest;

import com.example.examplemod.client.ExampleModConfigScreen;
import com.example.examplemod.config.ExampleModConfig;
import me.roundaround.allay.api.gametest.ClientGameTest;
import me.roundaround.trove.client.gui.screen.ColorPickerSubScreen;
import me.roundaround.trove.client.gui.screen.ConfigScreen;
import me.roundaround.trove.client.gui.widget.config.ConfigListWidget;
import me.roundaround.trove.config.option.ConfigOption;
import me.roundaround.trove.gametest.ClientTest;
import me.roundaround.trove.gametest.ClientTestContext;
import me.roundaround.trove.gametest.ClientWorld;
import me.roundaround.trove.gametest.screenshot.Region;
import me.roundaround.trove.gametest.screenshot.ScreenshotSpec;
import net.minecraft.client.gui.components.EditBox;

/**
 * Golden-screenshot demo (Trove 1.5.0): open the config screen over a
 * deterministic backdrop (test world, camera straight down — no sky, clouds,
 * or panorama in frame) and compare against the checked-in golden. Record or
 * refresh the golden with {@code ./gradlew :fabric:runClientGameTests -PupdateGoldens}.
 */
@ClientGameTest
public class ConfigScreenGoldenTest implements ClientTest {
  @Override
  public void runTest(ClientTestContext context) {
    // The dev run dir may hold a saved config with non-default values (it did,
    // on NeoForge) — pin every pending value to its default for the capture.
    ExampleModConfig.INSTANCE.getAll().forEach(ConfigOption::setDefault);

    try (ClientWorld world = context.worldBuilder().create()) {
      world.lookDown();
      context.waitTicks(5);

      // Take the capture-window resize up front — it re-inits the open
      // screen, which would discard the scroll below.
      context.stabilizeForScreenshots();

      context.setScreen(() -> new ExampleModConfigScreen(null));
      context.waitForScreen(ExampleModConfigScreen.class);
      context.waitTicks(5);

      // Scroll to the bottom so the 1.5.0 color row (swatch + hex + brush)
      // is in frame.
      ConfigListWidget list = context.widget(ConfigListWidget.class);
      context.runOnClient(mc -> list.setScrollAmount(list.getMaxScroll()));
      context.waitTicks(2);

      // Text fields blink their edit cursor — persistent animation, so
      // redact each one (anchored to the live widget bounds).
      ScreenshotSpec configScreenSpec = ScreenshotSpec.named("config-screen");
      for (EditBox textField : context.widgets(EditBox.class)) {
        configScreenSpec.redact(Region.widget(textField));
      }
      context.assertScreenshot(configScreenSpec);

      ConfigScreen parent = (ConfigScreen) context.currentScreen();
      context.setScreen(() -> new ColorPickerSubScreen(parent, ExampleModConfig.INSTANCE.hudColor));
      context.waitForScreen(ColorPickerSubScreen.class);
      context.waitTicks(5);

      context.assertScreenshot("color-picker");
    }
  }
}

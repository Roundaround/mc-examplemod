package com.example.examplemod.gametest;

import com.example.examplemod.client.ExampleModConfigScreen;
import com.example.examplemod.config.ExampleModConfig;
import me.roundaround.allay.api.gametest.ClientGameTest;
import me.roundaround.trove.client.gui.screen.ColorPickerSubScreen;
import me.roundaround.trove.client.gui.screen.ConfigScreen;
import me.roundaround.trove.gametest.ClientTest;
import me.roundaround.trove.gametest.ClientTestContext;
import me.roundaround.trove.gametest.GameTestAssertionException;
import me.roundaround.trove.util.Color;
import net.minecraft.client.gui.components.AbstractWidget;

/**
 * Drags the color picker's hue strip with the pointer helpers (Trove 1.8.0): a real mouse-down, eight
 * drag steps and a release, the input path a slider needs and {@code clickWidget} can't drive.
 */
@ClientGameTest
public class ColorPickerDragTest implements ClientTest {
  @Override
  public void runTest(ClientTestContext context) {
    ExampleModConfig.INSTANCE.hudColor.setDefault();
    context.onCleanup(() -> context.runOnClient(mc -> ExampleModConfig.INSTANCE.hudColor.revert()));

    context.setScreen(() -> new ExampleModConfigScreen(null));
    context.waitForScreen(ExampleModConfigScreen.class);
    ConfigScreen parent = (ConfigScreen) context.currentScreen();
    context.setScreen(() -> new ColorPickerSubScreen(parent, ExampleModConfig.INSTANCE.hudColor));
    context.waitForScreen(ColorPickerSubScreen.class);
    context.waitTicks(5);

    // The first gradient strip (package-private in Trove, so found by name) is hue, top 0° to bottom 360°;
    // the default color is green, hue 120°.
    AbstractWidget hue = context.widgets(AbstractWidget.class).stream()
        .filter(widget -> widget.getClass().getSimpleName().equals("GradientStripWidget"))
        .findFirst()
        .orElseThrow(() -> new GameTestAssertionException("the color picker has no gradient strip"));
    int[] bounds = context.computeOnClient(mc -> new int[] {hue.getX(), hue.getY(), hue.getWidth(), hue.getHeight()});
    double x = bounds[0] + bounds[2] / 2.0;
    context.drag(x, bounds[1] + 1, x, bounds[1] + (bounds[3] - 1) * 0.5);

    Color picked = context.computeOnClient(mc -> ExampleModConfig.INSTANCE.hudColor.getPendingValue());
    if (picked.red() > 0x60 || picked.green() < 0xE0 || picked.blue() < 0xE0) {
      throw new GameTestAssertionException(
          "dragging the hue strip to its middle should give cyan (hue ~180°) but gave #" + Integer.toHexString(picked.rgb())
              + " (strip at " + java.util.Arrays.toString(bounds) + ")");
    }
  }
}

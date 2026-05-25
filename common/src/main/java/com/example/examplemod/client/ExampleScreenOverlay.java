package com.example.examplemod.client;

import com.example.examplemod.network.ExampleNetworking;
import me.roundaround.trove.client.gui.util.ScreenWidgets;
import me.roundaround.trove.event.ScreenLifecycle;
import me.roundaround.trove.network.TroveNetworking;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;

public final class ExampleScreenOverlay {
    private ExampleScreenOverlay() {
    }

    public static void register() {
        ScreenLifecycle.afterInit(screen -> {
            if (!(screen instanceof AbstractContainerScreen<?>)) {
                return;
            }
            ScreenWidgets.addWidget(screen, Button.builder(
                    Component.translatable("examplemod.ping.button"),
                    btn -> TroveNetworking.sendToServer(
                            new ExampleNetworking.PingC2S("Button click!"))
            ).bounds(4, 4, 40, 20).build());
        });
    }
}

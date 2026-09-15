package com.example.examplemod.client;

import com.example.examplemod.network.ExampleNetworking;
import com.mojang.blaze3d.platform.InputConstants;
import me.roundaround.trove.client.KeyBindings;
import me.roundaround.trove.event.ClientLifecycle;
import me.roundaround.trove.network.TroveNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

public final class ExampleKeyBindings {
    private static final KeyMapping PING = KeyBindings.register(new KeyMapping(
            "key.examplemod.ping",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_P,
            KeyMapping.Category.MISC));

    private ExampleKeyBindings() {
    }

    public static void register() {
        ClientLifecycle.onTick(() -> {
            while (PING.consumeClick()) {
                TroveNetworking.sendToServer(
                        new ExampleNetworking.PingC2S("Hello from " + Minecraft.getInstance().getUser().getName()));
            }
        });
    }
}

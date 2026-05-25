package com.example.examplemod.network;

import com.example.examplemod.content.ExampleModIds;
import me.roundaround.trove.network.TroveNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import org.slf4j.LoggerFactory;

public final class ExampleNetworking {
    private ExampleNetworking() {
    }

    public static void register() {
        TroveNetworking.registerC2S(PingC2S.TYPE, PingC2S.CODEC, (payload, player) -> {
            LoggerFactory.getLogger("ExampleMod").info("[Ping] {} says: {}",
                    player.getGameProfile().name(), payload.message());
            player.sendSystemMessage(
                    Component.literal("[Ping] " + payload.message()));
        });
    }

    public record PingC2S(String message) implements CustomPacketPayload {
        public static final CustomPacketPayload.Type<PingC2S> TYPE = new CustomPacketPayload.Type<>(
                Identifier.fromNamespaceAndPath(ExampleModIds.NAMESPACE, "ping_c2s"));
        public static final StreamCodec<RegistryFriendlyByteBuf, PingC2S> CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, PingC2S::message, PingC2S::new);

        @Override
        public @NotNull Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}

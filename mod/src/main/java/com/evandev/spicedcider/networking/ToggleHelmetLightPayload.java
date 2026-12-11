package com.evandev.spicedcider.networking;

import com.evandev.spicedcider.SpicedCider;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public record ToggleHelmetLightPayload() implements CustomPacketPayload {
    public static final ToggleHelmetLightPayload INSTANCE = new ToggleHelmetLightPayload();
    public static final Type<ToggleHelmetLightPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "toggle_helmet_light"));
    public static final StreamCodec<ByteBuf, ToggleHelmetLightPayload> CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

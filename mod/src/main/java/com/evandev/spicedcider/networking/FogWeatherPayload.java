package com.evandev.spicedcider.networking;

import com.evandev.spicedcider.SpicedCider;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public record FogWeatherPayload(boolean fog, boolean mist, boolean fast) implements CustomPacketPayload {
    public static final Type<FogWeatherPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "fog_weather"));

    public static final StreamCodec<ByteBuf, FogWeatherPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.BOOL, FogWeatherPayload::fog,
                    ByteBufCodecs.BOOL, FogWeatherPayload::mist,
                    ByteBufCodecs.BOOL, FogWeatherPayload::fast,
                    FogWeatherPayload::new);

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

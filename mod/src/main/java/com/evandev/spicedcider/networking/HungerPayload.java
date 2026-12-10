package com.evandev.spicedcider.networking;

import com.evandev.spicedcider.SpicedCider;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public record HungerPayload(float pips, int adrenaline, boolean feeding) implements CustomPacketPayload {
    public static final Type<HungerPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "hunger"));

    public static final StreamCodec<ByteBuf, HungerPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.FLOAT, HungerPayload::pips,
                    ByteBufCodecs.VAR_INT, HungerPayload::adrenaline,
                    ByteBufCodecs.BOOL, HungerPayload::feeding,
                    HungerPayload::new);

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

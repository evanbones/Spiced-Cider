package com.evandev.spicedcider.networking;

import com.evandev.spicedcider.SpicedCider;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public record AmmoPouchShownPayload(int entityId, boolean shown) implements CustomPacketPayload {
    public static final Type<AmmoPouchShownPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "ammo_pouch_shown"));

    public static final StreamCodec<ByteBuf, AmmoPouchShownPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, AmmoPouchShownPayload::entityId,
            ByteBufCodecs.BOOL, AmmoPouchShownPayload::shown,
            AmmoPouchShownPayload::new);

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

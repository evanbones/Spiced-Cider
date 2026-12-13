package com.evandev.spicedcider.networking;

import com.evandev.spicedcider.SpicedCider;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public record QuarkRestockPayload(boolean enabled) implements CustomPacketPayload {
    public static final Type<QuarkRestockPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "quark_restock"));
    public static final StreamCodec<ByteBuf, QuarkRestockPayload> CODEC =
            ByteBufCodecs.BOOL.map(QuarkRestockPayload::new, QuarkRestockPayload::enabled);

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

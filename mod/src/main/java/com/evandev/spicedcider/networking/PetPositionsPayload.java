package com.evandev.spicedcider.networking;

import com.evandev.spicedcider.SpicedCider;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public record PetPositionsPayload(Map<UUID, GlobalPos> positions) implements CustomPacketPayload {
    public static final Type<PetPositionsPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "pet_positions"));

    public static final StreamCodec<ByteBuf, PetPositionsPayload> CODEC =
            ByteBufCodecs.<ByteBuf, UUID, GlobalPos, Map<UUID, GlobalPos>>map(HashMap::new, UUIDUtil.STREAM_CODEC, GlobalPos.STREAM_CODEC)
                    .map(PetPositionsPayload::new, PetPositionsPayload::positions);

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

package com.evandev.spicedcider.networking;

import com.evandev.spicedcider.SpicedCider;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public record RollerDoorPayload(int entityId, BlockPos localPos, float openness, int stored) implements CustomPacketPayload {
    public static final Type<RollerDoorPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "roller_door"));

    public static final StreamCodec<ByteBuf, RollerDoorPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, RollerDoorPayload::entityId,
                    BlockPos.STREAM_CODEC, RollerDoorPayload::localPos,
                    ByteBufCodecs.FLOAT, RollerDoorPayload::openness,
                    ByteBufCodecs.VAR_INT, RollerDoorPayload::stored,
                    RollerDoorPayload::new);

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

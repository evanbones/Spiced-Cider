package com.evandev.spicedcider.networking;

import com.evandev.spicedcider.SpicedCider;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public record ToolboxPositionsPayload(List<GlobalPos> positions) implements CustomPacketPayload {
    public static final Type<ToolboxPositionsPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "toolbox_positions"));

    public static final StreamCodec<ByteBuf, ToolboxPositionsPayload> CODEC =
            GlobalPos.STREAM_CODEC.apply(ByteBufCodecs.list()).map(ToolboxPositionsPayload::new, ToolboxPositionsPayload::positions);

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

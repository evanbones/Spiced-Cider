package com.evandev.spicedcider.networking;

import com.evandev.spicedcider.SpicedCider;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public record PathfinderQuillsPayload(List<Quill> quills) implements CustomPacketPayload {
    public static final Type<PathfinderQuillsPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "pathfinder_quills"));

    public record Quill(ItemStack stack, List<ResourceLocation> structures) {
        public static final StreamCodec<RegistryFriendlyByteBuf, Quill> STREAM_CODEC = StreamCodec.composite(
                ItemStack.STREAM_CODEC, Quill::stack,
                ResourceLocation.STREAM_CODEC.apply(ByteBufCodecs.list()), Quill::structures,
                Quill::new);
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, PathfinderQuillsPayload> CODEC = StreamCodec.composite(
            Quill.STREAM_CODEC.apply(ByteBufCodecs.list()), PathfinderQuillsPayload::quills,
            PathfinderQuillsPayload::new);

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

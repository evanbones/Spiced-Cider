package com.evandev.spicedcider.compat.supplementaries;

import com.evandev.spicedcider.compat.curios.CuriosCompat;
import io.netty.buffer.ByteBuf;
import net.mehvahdjukaar.supplementaries.common.utils.SlotReference;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public record CurioSlotReference(String identifier, int index) implements SlotReference {
    public static final StreamCodec<ByteBuf, CurioSlotReference> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, CurioSlotReference::identifier,
            ByteBufCodecs.VAR_INT, CurioSlotReference::index,
            CurioSlotReference::new);

    @Override
    public ItemStack get(LivingEntity entity) {
        return CuriosCompat.stackIn(entity, this.identifier, this.index);
    }

    @Override
    public StreamCodec<ByteBuf, CurioSlotReference> getCodec() {
        return CODEC;
    }
}

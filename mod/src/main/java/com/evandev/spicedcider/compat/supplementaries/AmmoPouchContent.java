package com.evandev.spicedcider.compat.supplementaries;

import com.evandev.spicedcider.registry.ModTags;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.mehvahdjukaar.supplementaries.common.items.components.SelectableContainerContent;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class AmmoPouchContent extends SelectableContainerContent<AmmoPouchContent.Mutable> {
    public static final Codec<AmmoPouchContent> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ItemStack.OPTIONAL_CODEC.listOf().fieldOf("items").forGetter(AmmoPouchContent::getContentCopy),
            Codec.INT.optionalFieldOf("selected_slot", 0).forGetter(AmmoPouchContent::getSelectedSlot)
    ).apply(instance, AmmoPouchContent::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, AmmoPouchContent> STREAM_CODEC = StreamCodec.composite(
            ItemStack.OPTIONAL_LIST_STREAM_CODEC, AmmoPouchContent::getContentCopy,
            ByteBufCodecs.INT, AmmoPouchContent::getSelectedSlot,
            AmmoPouchContent::new);

    public AmmoPouchContent(List<ItemStack> stacks, int selected) {
        super(stacks, selected);
    }

    public static AmmoPouchContent empty(int size) {
        return new AmmoPouchContent(NonNullList.withSize(size, ItemStack.EMPTY), 0);
    }

    @Override
    public Mutable toMutable() {
        return new Mutable(this);
    }

    public static class Mutable extends SelectableContainerContent.Mut<AmmoPouchContent> {
        protected Mutable(SelectableContainerContent<?> content) {
            super(content);
        }

        @Override
        public AmmoPouchContent toImmutable() {
            return new AmmoPouchContent(this.stacks, this.selectedSlot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.is(ModTags.Items.MUSKET_AMMO);
        }
    }
}

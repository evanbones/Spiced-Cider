package com.evandev.spicedcider.compat.beams;

import com.syl.beams.items.BeamItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class StoneBeamItem extends BeamItem {
    private final ResourceLocation stone;

    public StoneBeamItem(Properties properties, String woodType, ResourceLocation stone) {
        super(properties, woodType);
        this.stone = stone;
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        return Component.translatable("item.spicedcider.stone_beam", BuiltInRegistries.BLOCK.get(this.stone).getName());
    }
}

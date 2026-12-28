package com.evandev.spicedcider.entities.vehicle;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.Tags;
import org.jetbrains.annotations.Nullable;

public enum PlowTool {
    HOE(SoundEvents.HOE_TILL),
    SHOVEL(SoundEvents.SHOVEL_FLATTEN),
    SHEARS(SoundEvents.SHEEP_SHEAR);

    public final SoundEvent sound;

    PlowTool(SoundEvent sound) {
        this.sound = sound;
    }

    @Nullable
    public static PlowTool of(ItemStack stack) {
        if (stack.is(ItemTags.HOES)) return HOE;
        if (stack.is(ItemTags.SHOVELS)) return SHOVEL;
        return stack.is(Tags.Items.TOOLS_SHEAR) ? SHEARS : null;
    }
}

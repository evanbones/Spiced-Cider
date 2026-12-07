package com.evandev.spicedcider.compat.create;

import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class HoneyGlue {
    public static final TagKey<Item> CHASSIS_GLUE = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("spicedcider", "chassis_glue"));

    public static boolean isHoney() {
        return !Items.SLIME_BALL.builtInRegistryHolder().is(CHASSIS_GLUE);
    }

    public static ItemParticleOption particle() {
        return new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.HONEY_BLOCK));
    }
}

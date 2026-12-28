package com.evandev.spicedcider.compat.slimetime;

import cc.cassian.slime.api.SlimeColor;
import cc.cassian.slime.api.VariatedSlimeAccess;
import cc.cassian.slime.registry.SlimeDataComponents;
import com.evandev.spicedcider.registry.ModAttachments;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class SplatColor {
    public static final int DEFAULT = 0;
    private static int source = DEFAULT;

    public static void begin(Entity slime) {
        source = slime instanceof VariatedSlimeAccess access ? argb(access.slimeTime$getVariant()) : DEFAULT;
    }

    public static void begin(ItemStack slimeball) {
        source = argb(slimeball.get(SlimeDataComponents.DYED_COLOR));
    }

    public static void end() {
        source = DEFAULT;
    }

    public static void apply(LivingEntity target) {
        if (target.getData(ModAttachments.SLIME_SPLAT_COLOR) != source) target.setData(ModAttachments.SLIME_SPLAT_COLOR, source);
    }

    public static int get(LivingEntity target) {
        return target.getData(ModAttachments.SLIME_SPLAT_COLOR);
    }

    private static int argb(@Nullable SlimeColor color) {
        return color == null || color == SlimeColor.LIME ? DEFAULT : color.argb();
    }
}

package com.evandev.spicedcider.compat.slimetime;

import cc.cassian.slime.api.SlimeColor;
import cc.cassian.slime.api.VariatedSlimeAccess;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Slime;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

import java.util.List;

public final class SummonedSlimeColor {
    private static final String PREFIX = "spicedcider.slime_color.";

    public static void register() {
        NeoForge.EVENT_BUS.addListener(SummonedSlimeColor::onJoin);
    }

    private static void onJoin(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide()) apply(event.getEntity());
    }

    public static void apply(Entity entity) {
        if (!(entity instanceof Slime slime)) return;
        for (String tag : List.copyOf(slime.getTags())) {
            if (!tag.startsWith(PREFIX)) continue;
            slime.removeTag(tag);
            String name = tag.substring(PREFIX.length());
            for (SlimeColor color : SlimeColor.values()) {
                if (color.getSerializedName().equals(name) && slime instanceof VariatedSlimeAccess access) {
                    access.slimeTime$setVariant(color);
                }
            }
        }
    }
}

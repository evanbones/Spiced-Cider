package com.evandev.spicedcider.compat.redomesticate;

import com.evandev.redomesticate.util.TameableUtils;
import net.minecraft.world.entity.LivingEntity;

import java.util.UUID;

public class CollarTags {
    public static UUID collaredOwner(LivingEntity entity) {
        return TameableUtils.hasCollar(entity) ? TameableUtils.getOwnerUUIDOf(entity) : null;
    }
}

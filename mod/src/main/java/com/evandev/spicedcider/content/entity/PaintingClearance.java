package com.evandev.spicedcider.content.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public class PaintingClearance {
    private static final double FLOOR_COVERING = 0.0625 + 1.0E-4;

    public static boolean noCollision(Level level, Entity entity) {
        if (!(entity instanceof Painting painting) || !painting.getDirection().getAxis().isHorizontal()) {
            return level.noCollision(entity);
        }
        AABB box = entity.getBoundingBox();
        return level.noCollision(entity, box.setMinY(Math.min(box.minY + FLOOR_COVERING, box.maxY)));
    }
}

package com.evandev.spicedcider.compat.offgrid;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class OverhangShapes {
    private static final double EPSILON = 1.0E-4; // epsilon my beloved

    public static VoxelShape withinCell(VoxelShape shape, Vec3 offset) {
        if (shape.isEmpty()) return shape;
        AABB cell = new AABB(offset.x, offset.y, offset.z, offset.x + 1.0, offset.y + 1.0, offset.z + 1.0);
        AABB bounds = shape.bounds();
        AABB roomy = cell.inflate(EPSILON);
        if (roomy.minX <= bounds.minX && roomy.minY <= bounds.minY && roomy.minZ <= bounds.minZ
                && roomy.maxX >= bounds.maxX && roomy.maxY >= bounds.maxY && roomy.maxZ >= bounds.maxZ) {
            return shape;
        }
        return Shapes.join(shape, Shapes.create(cell), BooleanOp.AND);
    }
}

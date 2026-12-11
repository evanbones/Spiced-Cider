package com.evandev.spicedcider.client;

import com.evandev.spicedcider.content.casting.CrucibleBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

public class CrucibleTargeting {
    private static final double CENTER_REACH = 0.999;

    public static HitResult retarget(Entity entity, HitResult hit, double range, float partialTick) {
        Level level = entity.level();
        Vec3 from = entity.getEyePosition(partialTick);
        Vec3 to = from.add(entity.getViewVector(partialTick).scale(range));
        CollisionContext context = CollisionContext.of(entity);
        BlockHitResult crucible = BlockGetter.traverseBlocks(from, to, null, (ignored, pos) -> {
            BlockPos above = pos.above();
            BlockState state = level.getBlockState(above);
            if (!(state.getBlock() instanceof CrucibleBlock) || CrucibleBlock.drop(state) <= 0.0F) return null;
            return state.getShape(level, above, context).clip(from, to, above);
        }, ignored -> null);
        if (crucible == null) return hit;
        if (hit.getType() != HitResult.Type.MISS && hit.getLocation().distanceToSqr(from) < crucible.getLocation().distanceToSqr(from) - 1.0E-7) return hit;
        BlockPos pos = crucible.getBlockPos();
        Vec3 location = crucible.getLocation();
        double minY = pos.getY() + 0.5 - CENTER_REACH;
        if (location.y < minY) location = new Vec3(location.x, minY, location.z);
        return new BlockHitResult(location, crucible.getDirection(), pos, crucible.isInside());
    }
}

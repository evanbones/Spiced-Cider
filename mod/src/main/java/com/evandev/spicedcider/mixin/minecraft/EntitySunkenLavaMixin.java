package com.evandev.spicedcider.mixin.minecraft;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Entity.class)
public abstract class EntitySunkenLavaMixin {
    @Shadow
    public abstract boolean onGround();

    @Shadow
    public abstract Level level();

    @Shadow
    public abstract AABB getBoundingBox();

    @Shadow
    public abstract BlockPos getOnPos();

    @ModifyReturnValue(method = "isInLava", at = @At("RETURN"))
    private boolean spicedcider$ignoreSunkenFeet(boolean inLava) {
        if (!inLava || !this.onGround()) return inLava;
        Level level = this.level();
        BlockPos below = this.getOnPos();
        BlockState support = level.getBlockState(below);
        double top = support.getCollisionShape(level, below).max(Direction.Axis.Y);
        if (top <= 0.0 || top >= 1.0) return true;
        double floor = below.getY() + 1.0;
        AABB box = this.getBoundingBox().deflate(0.001);
        if (box.minY >= floor) return true;
        return spicedcider$lavaReaches(level, box.setMinY(floor));
    }

    @Unique
    private static boolean spicedcider$lavaReaches(Level level, AABB box) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = Mth.floor(box.minX); x < Mth.ceil(box.maxX); x++) {
            for (int y = Mth.floor(box.minY); y < Mth.ceil(box.maxY); y++) {
                for (int z = Mth.floor(box.minZ); z < Mth.ceil(box.maxZ); z++) {
                    pos.set(x, y, z);
                    FluidState fluid = level.getFluidState(pos);
                    if (fluid.is(FluidTags.LAVA) && y + fluid.getHeight(level, pos) >= box.minY) return true;
                }
            }
        }
        return false;
    }
}

package com.evandev.spicedcider.mixin.beams.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.syl.beams.client.renderer.beam.BeamPrismRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@IfModLoaded("beams")
@Mixin(value = BeamPrismRenderer.class, remap = false)
public class BeamPrismRendererLightMixin {

    @WrapOperation(method = "buildCache", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/BlockPos;containing(Lnet/minecraft/core/Position;)Lnet/minecraft/core/BlockPos;"))
    private static BlockPos spicedcider$lightInFrontOfFace(Position centerline, Operation<BlockPos> original, @Local(argsOnly = true, ordinal = 0) Vec3 start, @Local(argsOnly = true, ordinal = 1) Vec3 end, @Local(argsOnly = true, ordinal = 2) Vec3 origin, @Local(argsOnly = true) BlockAndTintGetter level, @Local Vec3[] corners) {
        Vec3 center = new Vec3(centerline.x(), centerline.y(), centerline.z());
        Vec3 face = corners[0].add(corners[1]).add(corners[2]).add(corners[3]).scale(0.25).add(origin);
        Vec3 outward = face.subtract(center);
        if (outward.lengthSqr() < 1.0E-4) {
            Vec3 axis = end.subtract(start);
            outward = center.distanceToSqr(end.add(origin)) < center.distanceToSqr(start.add(origin)) ? axis : axis.reverse();
        }
        Vec3 front = face.add(outward.normalize().scale(0.05));
        BlockPos pos = original.call(front);
        if (!spicedcider$blocksLight(level, pos)) return pos;
        for (Vec3 edge : new Vec3[]{corners[1].subtract(corners[0]), corners[2].subtract(corners[1])}) {
            Vec3 aside = edge.normalize().scale(0.18);
            for (Vec3 sample : new Vec3[]{front.add(aside), front.subtract(aside)}) {
                BlockPos candidate = original.call(sample);
                if (!spicedcider$blocksLight(level, candidate)) return candidate;
            }
        }
        return pos;
    }

    @Unique
    private static boolean spicedcider$blocksLight(BlockAndTintGetter level, BlockPos pos) {
        return level.getBlockState(pos).getLightBlock(level, pos) >= 15;
    }

    @Inject(method = "resolveLightPos", at = @At("HEAD"), cancellable = true)
    private static void spicedcider$brightestOpenNeighbour(BlockAndTintGetter level, BlockPos pos, CallbackInfoReturnable<BlockPos> cir) {
        if (!spicedcider$blocksLight(level, pos)) {
            cir.setReturnValue(pos);
            return;
        }
        BlockPos best = pos;
        int brightest = -1;
        for (Direction direction : Direction.values()) {
            BlockPos candidate = pos.relative(direction);
            if (spicedcider$blocksLight(level, candidate)) continue;
            int light = level.getRawBrightness(candidate, 0);
            if (light > brightest) {
                brightest = light;
                best = candidate;
            }
        }
        cir.setReturnValue(best);
    }
}

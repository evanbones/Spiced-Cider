package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.content.handler.PaleGardenAvoidance;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.QuartPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WalkNodeEvaluator.class)
public class WalkNodeEvaluatorPaleGardenMixin {
    @Unique
    private boolean spicedcider$avoidPaleGarden;
    @Unique
    private long spicedcider$lastQuart = Long.MIN_VALUE;
    @Unique
    private boolean spicedcider$lastQuartPale;

    @Inject(method = "prepare", at = @At("TAIL"))
    private void spicedcider$preparePaleGarden(PathNavigationRegion level, Mob mob, CallbackInfo ci) {
        this.spicedcider$avoidPaleGarden = PaleGardenAvoidance.affects(mob) && !PaleGardenAvoidance.inPaleGarden(mob);
        this.spicedcider$lastQuart = Long.MIN_VALUE;
    }

    @Inject(method = "done", at = @At("HEAD"))
    private void spicedcider$donePaleGarden(CallbackInfo ci) {
        this.spicedcider$avoidPaleGarden = false;
    }

    @ModifyReturnValue(method = "getPathTypeOfMob", at = @At("RETURN"))
    private PathType spicedcider$blockPaleGarden(PathType original, PathfindingContext context, int x, int y, int z, Mob mob) {
        if (!this.spicedcider$avoidPaleGarden || original == PathType.BLOCKED) return original;
        int quartX = QuartPos.fromBlock(x);
        int quartY = QuartPos.fromBlock(y);
        int quartZ = QuartPos.fromBlock(z);
        long quart = ((long) quartX & 0x3FFFFFL) << 42 | ((long) quartY & 0xFFFFFL) << 22 | (long) quartZ & 0x3FFFFFL;
        if (quart != this.spicedcider$lastQuart) {
            this.spicedcider$lastQuart = quart;
            this.spicedcider$lastQuartPale = PaleGardenAvoidance.isPaleGardenQuart(mob.level(), quartX, quartY, quartZ);
        }
        return this.spicedcider$lastQuartPale ? PathType.BLOCKED : original;
    }
}

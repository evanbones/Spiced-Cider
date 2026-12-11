package com.evandev.spicedcider.mixin.tide;

import com.evandev.spicedcider.content.roe.RoeMedium;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("tide")
@Mixin(targets = "com.li64.tide.registries.entities.fish.TideVoidFish$VoidFishSwimGoal", remap = false)
public abstract class VoidFishSwimGoalMixin extends RandomStrollGoal {

    private VoidFishSwimGoalMixin(PathfinderMob mob, double speed, int interval) {
        super(mob, speed, interval);
    }

    @ModifyReturnValue(method = "isValidPos", at = @At("RETURN"))
    private boolean spicedcider$wanderInTears(boolean original, Vec3 pos) {
        boolean tearsTarget = this.spicedcider$isTears(pos);
        if (this.spicedcider$inTears()) return tearsTarget;
        return original || tearsTarget;
    }

    @ModifyReturnValue(method = "getPosition", at = @At("RETURN"))
    private @Nullable Vec3 spicedcider$stayInTears(@Nullable Vec3 original) {
        if (original == null || !this.spicedcider$inTears()) return original;
        return this.spicedcider$isTears(original) ? original : null;
    }

    @Unique
    private boolean spicedcider$inTears() {
        return this.mob.level().getFluidState(this.mob.blockPosition()).is(RoeMedium.DIMENSIONAL_TEARS);
    }

    @Unique
    private boolean spicedcider$isTears(Vec3 pos) {
        return this.mob.level().getFluidState(BlockPos.containing(pos)).is(RoeMedium.DIMENSIONAL_TEARS);
    }
}

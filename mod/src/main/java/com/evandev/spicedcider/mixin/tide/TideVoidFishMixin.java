package com.evandev.spicedcider.mixin.tide;

import com.evandev.spicedcider.content.roe.RoeMedium;
import com.li64.tide.registries.entities.fish.TideVoidFish;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("tide")
@Mixin(value = TideVoidFish.class, remap = false)
public class TideVoidFishMixin {

    @ModifyReturnValue(method = "isInWater", at = @At("RETURN"))
    private boolean spicedcider$swimInTears(boolean original) {
        if (original) return true;
        Entity fish = (Entity) (Object) this;
        return fish.level().getFluidState(fish.blockPosition()).is(RoeMedium.DIMENSIONAL_TEARS);
    }

    @Inject(method = "travel", at = @At("HEAD"))
    private void spicedcider$stayUnderTears(Vec3 input, CallbackInfo ci) {
        Entity fish = (Entity) (Object) this;
        BlockPos pos = fish.blockPosition();
        FluidState fluid = fish.level().getFluidState(pos);
        if (!fluid.is(RoeMedium.DIMENSIONAL_TEARS) || fish.level().getFluidState(pos.above()).is(RoeMedium.DIMENSIONAL_TEARS)) return;
        double surface = pos.getY() + fluid.getHeight(fish.level(), pos);
        Vec3 motion = fish.getDeltaMovement();
        if (fish.getY() + fish.getBbHeight() > surface && motion.y > 0) {
            fish.setDeltaMovement(motion.x, -0.02, motion.z);
        }
    }
}

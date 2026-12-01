package com.evandev.spicedcider.mixin.nomansland;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("nomansland")
@Mixin(targets = "com.farcr.nomansland.common.block.IciclesBlock")
public class IciclesNoContactDamageMixin {
    @Inject(method = "entityInside", at = @At("HEAD"), cancellable = true)
    private void spicedcider$noContactDamage(BlockState state, Level level, BlockPos pos, Entity entity, CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "hitRider", at = @At("HEAD"), cancellable = true, remap = false)
    private static void spicedcider$noRiderDamage(LivingEntity entity, CallbackInfo ci) {
        ci.cancel();
    }
}

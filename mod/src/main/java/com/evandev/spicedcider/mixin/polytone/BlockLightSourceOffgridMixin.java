package com.evandev.spicedcider.mixin.polytone;

import com.evandev.spicedcider.compat.polytone.OverlayLightPos;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import dev.tazer.offgrid.world.EffectOffset;
import net.mehvahdjukaar.polytone.content.shaders.light.BlockLightSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("polytone")
@IfModLoaded("offgrid")
@Mixin(value = BlockLightSource.class, remap = false)
public class BlockLightSourceOffgridMixin {

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/BlockPos;getCenter()Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 spicedcider$followOffgridOffset(BlockPos pos, Operation<Vec3> original, @Local(argsOnly = true) ClientLevel level) {
        if (pos instanceof OverlayLightPos overlay) return original.call(pos).add(overlay.offset());
        return original.call(pos).add(EffectOffset.forBlock(level, pos, level.getBlockState(pos)));
    }
}

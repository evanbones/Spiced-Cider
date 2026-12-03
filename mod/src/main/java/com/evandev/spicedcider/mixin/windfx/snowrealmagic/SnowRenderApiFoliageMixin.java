package com.evandev.spicedcider.mixin.windfx.snowrealmagic;

import com.evandev.spicedcider.client.windfx.compat.SnowQuadColor;
import com.evandev.spicedcider.client.windfx.model.FoliageRenderContext;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@IfModLoaded("snowrealmagic")
@Mixin(targets = "snownee.snow.client.FabricRendererRenderAPI", remap = false)
public abstract class SnowRenderApiFoliageMixin {
    @Shadow
    @Final
    private BlockAndTintGetter level;

    @Shadow
    @Final
    private BlockPos pos;

    @Inject(method = "render", at = @At("HEAD"), require = 0)
    private void spicedcider$pushContext(CallbackInfoReturnable<Boolean> cir) {
        FoliageRenderContext.push(level, pos);
    }

    @Inject(method = "render", at = @At("RETURN"), require = 0)
    private void spicedcider$popContext(CallbackInfoReturnable<Boolean> cir) {
        FoliageRenderContext.pop();
    }

    @Coerce
    @WrapOperation(method = "/^lambda\\$render\\$\\d+$/", require = 0, at = @At(value = "INVOKE", target = "Lnet/fabricmc/fabric/api/renderer/v1/mesh/MutableQuadView;color(II)Lnet/fabricmc/fabric/api/renderer/v1/mesh/MutableQuadView;"))
    private Object spicedcider$keepMarker(@Coerce Object quad, int vertex, int color, Operation<Object> original) {
        return original.call(quad, vertex, SnowQuadColor.keepMarker(quad, vertex, color));
    }
}

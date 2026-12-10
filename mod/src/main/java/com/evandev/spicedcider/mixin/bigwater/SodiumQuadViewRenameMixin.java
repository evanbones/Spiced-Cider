package com.evandev.spicedcider.mixin.bigwater;

import com.bawnorton.mixinsquared.TargetHandler;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.caffeinemc.mods.sodium.client.model.quad.ModelQuadView;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.DefaultFluidRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("bigwater")
@IfModLoaded(value = "sodium", minVersion = "0.8.14")
@Mixin(value = DefaultFluidRenderer.class, priority = 1500, remap = false)
public abstract class SodiumQuadViewRenameMixin {

    @TargetHandler(mixin = "bigwater.mixin.SodiumFluidRendererRedirect", name = "bigwater$writeFlatQuad")
    @WrapOperation(method = "@MixinSquared:Handler", at = @At(value = "INVOKE", target = "Lnet/caffeinemc/mods/sodium/client/model/quad/ModelQuadView;getTexU(I)F"))
    private float spicedcider$renamedTexU(ModelQuadView quad, int index, Operation<Float> original) {
        return quad.sodium$getTexU(index);
    }

    @TargetHandler(mixin = "bigwater.mixin.SodiumFluidRendererRedirect", name = "bigwater$writeFlatQuad")
    @WrapOperation(method = "@MixinSquared:Handler", at = @At(value = "INVOKE", target = "Lnet/caffeinemc/mods/sodium/client/model/quad/ModelQuadView;getTexV(I)F"))
    private float spicedcider$renamedTexV(ModelQuadView quad, int index, Operation<Float> original) {
        return quad.sodium$getTexV(index);
    }
}

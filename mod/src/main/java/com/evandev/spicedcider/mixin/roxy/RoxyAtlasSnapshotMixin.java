package com.evandev.spicedcider.mixin.roxy;

import com.evandev.spicedcider.compat.voxy.RoxyAtlasSnapshot;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import me.cortex.voxy.client.core.model.bakery.SoftwareRasterizer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("roxy")
@Mixin(targets = "me.cortex.voxy.client.core.model.bakery.SoftwareModelTextureBakery", remap = false)
public class RoxyAtlasSnapshotMixin {

    @WrapOperation(method = "setupTexture", require = 0, at = @At(value = "INVOKE", target = "Lnet/rasanovum/roxy/bridge/RoxyTextureBridge;setupBlockAtlas(Ljava/lang/Object;)V"))
    private void spicedcider$readAtlasCopy(Object rasterizer, Operation<Void> original) {
        if (!(rasterizer instanceof SoftwareRasterizer target) || !RoxyAtlasSnapshot.load(target)) original.call(rasterizer);
    }
}

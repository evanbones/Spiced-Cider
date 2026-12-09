package com.evandev.spicedcider.mixin.minecraft.client;

import com.evandev.spicedcider.client.handlantern.HandLanternCone;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("polytone")
@Mixin(targets = "net.minecraft.client.renderer.ShaderInstance$1")
public class ShaderInstanceImportConeMixin {

    @ModifyReturnValue(method = "applyImport", at = @At("RETURN"))
    private String spicedcider$addLanternCones(String source, boolean relative, String name) {
        return HandLanternCone.patchInclude(name, source);
    }
}

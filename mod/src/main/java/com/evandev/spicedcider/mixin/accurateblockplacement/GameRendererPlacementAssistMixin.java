package com.evandev.spicedcider.mixin.accurateblockplacement;

import com.evandev.spicedcider.compat.accurateblockplacement.PlacementAssist;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("accurateblockplacement")
@IfModLoaded("quark")
@Mixin(value = GameRenderer.class, priority = 1100)
public class GameRendererPlacementAssistMixin {
    @Inject(method = "pick(F)V", at = @At("RETURN"))
    private void spicedcider$assistPlacement(float partialTicks, CallbackInfo ci) {
        PlacementAssist.afterPick(Minecraft.getInstance());
    }
}

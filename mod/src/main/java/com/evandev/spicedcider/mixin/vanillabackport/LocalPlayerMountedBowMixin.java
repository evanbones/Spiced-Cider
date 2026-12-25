package com.evandev.spicedcider.mixin.vanillabackport;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.UseAnim;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("vanillabackport")
@Mixin(value = LocalPlayer.class, priority = 1500)
public class LocalPlayerMountedBowMixin {

    @ModifyReturnValue(method = "vb$isSlowDueToUsingItem", at = @At("RETURN"), remap = false)
    private boolean spicedcider$gallopWhileDrawing(boolean slowed) {
        LocalPlayer player = (LocalPlayer) (Object) this;
        return slowed && !(player.isPassenger() && player.getUseItem().getUseAnimation() == UseAnim.BOW);
    }
}

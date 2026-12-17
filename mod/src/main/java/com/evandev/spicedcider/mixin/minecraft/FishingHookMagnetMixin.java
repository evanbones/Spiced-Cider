package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.content.handler.FishingMagnet;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FishingHook.class)
public class FishingHookMagnetMixin {

    @Inject(method = "retrieve", at = @At("HEAD"))
    private void spicedcider$magnetStart(ItemStack rod, CallbackInfoReturnable<Integer> cir) {
        FishingMagnet.begin(((FishingHook) (Object) this).getPlayerOwner());
    }

    @Inject(method = "retrieve", at = @At("RETURN"))
    private void spicedcider$magnetEnd(ItemStack rod, CallbackInfoReturnable<Integer> cir) {
        FishingMagnet.end();
    }
}

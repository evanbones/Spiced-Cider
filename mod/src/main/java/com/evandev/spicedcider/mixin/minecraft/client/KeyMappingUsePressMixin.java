package com.evandev.spicedcider.mixin.minecraft.client;

import com.evandev.spicedcider.client.UseHold;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(KeyMapping.class)
public class KeyMappingUsePressMixin {
    @Inject(method = "consumeClick", at = @At("RETURN"))
    private void spicedcider$trackUsePress(CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.options != null && (Object) this == mc.options.keyUse) UseHold.pressed();
    }
}

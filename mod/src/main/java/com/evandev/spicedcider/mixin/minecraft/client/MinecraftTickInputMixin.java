package com.evandev.spicedcider.mixin.minecraft.client;

import com.evandev.spicedcider.client.TickInput;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Minecraft.class)
public class MinecraftTickInputMixin {
    @WrapOperation(method = "runTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;tick()V"))
    private void spicedcider$readInputBeforeTick(Minecraft minecraft, Operation<Void> original) {
        TickInput.drain();
        original.call(minecraft);
    }
}

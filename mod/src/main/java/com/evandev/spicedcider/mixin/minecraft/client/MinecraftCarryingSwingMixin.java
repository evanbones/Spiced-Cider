package com.evandev.spicedcider.mixin.minecraft.client;

import com.evandev.spicedcider.compat.carryon.CarryOnCompat;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@IfModLoaded("carryon")
@Mixin(Minecraft.class)
public class MinecraftCarryingSwingMixin {
    @Shadow
    @Nullable
    public LocalPlayer player;

    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void spicedcider$noSwingWhileCarrying(CallbackInfoReturnable<Boolean> cir) {
        if (player != null && CarryOnCompat.handsAreFull(player)) cir.setReturnValue(false);
    }

    @ModifyVariable(method = "continueAttack", at = @At("HEAD"), argsOnly = true)
    private boolean spicedcider$noMiningWhileCarrying(boolean attacking) {
        return attacking && (player == null || !CarryOnCompat.handsAreFull(player));
    }
}

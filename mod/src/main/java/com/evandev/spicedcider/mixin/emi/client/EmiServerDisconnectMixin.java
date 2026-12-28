package com.evandev.spicedcider.mixin.emi.client;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import dev.emi.emi.platform.EmiClient;
import dev.emi.emi.runtime.EmiReloadManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("emi")
@Mixin(Minecraft.class)
public class EmiServerDisconnectMixin {
    @Shadow
    public ClientLevel level;

    @Inject(method = "disconnect(Lnet/minecraft/client/gui/screens/Screen;Z)V", at = @At("HEAD"))
    private void spicedcider$clearEmi(CallbackInfo ci) {
        if (level == null || Minecraft.getInstance().hasSingleplayerServer()) return;
        EmiReloadManager.clear();
        EmiClient.onServer = false;
    }
}

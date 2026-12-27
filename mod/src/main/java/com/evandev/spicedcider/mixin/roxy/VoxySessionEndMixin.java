package com.evandev.spicedcider.mixin.roxy;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import me.cortex.voxy.client.ClientSessionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("voxy")
@Mixin(Minecraft.class)
public class VoxySessionEndMixin {

    @Inject(method = "disconnect(Lnet/minecraft/client/gui/screens/Screen;Z)V", at = @At("TAIL"))
    private void spicedcider$releaseVoxyStorage(Screen nextScreen, boolean keepResourcePacks, CallbackInfo ci) {
        if (ClientSessionEvents.inSession) ClientSessionEvents.sessionEnd();
    }
}

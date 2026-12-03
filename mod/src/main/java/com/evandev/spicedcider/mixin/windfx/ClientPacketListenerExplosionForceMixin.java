package com.evandev.spicedcider.mixin.windfx;

import com.evandev.spicedcider.client.windfx.interact.FoliageForces;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerExplosionForceMixin {

    @Inject(method = "handleExplosion", at = @At("TAIL"))
    private void spicedcider$explosionForce(ClientboundExplodePacket packet, CallbackInfo ci) {
        FoliageForces.explosion(packet.getX(), packet.getY(), packet.getZ(), packet.getPower());
    }
}

package com.evandev.spicedcider.mixin.personality;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.teamabnormals.personality.core.other.PersonalityClientEvents;
import com.teamabnormals.personality.core.other.PersonalityKeyBindings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("personality")
@Mixin(value = PersonalityClientEvents.class, remap = false)
public class SitToggleReleaseMixin {
    @Shadow
    public static boolean sitting;

    @Inject(method = "onClientTick", at = @At("HEAD"))
    private static void spicedcider$standUpReleasesToggle(ClientTickEvent.Pre event, CallbackInfo ci) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !sitting || !PersonalityKeyBindings.SIT.isDown()) return;
        Vec3 motion = player.getDeltaMovement();
        if (Math.abs(motion.x) <= 0.008 && Math.abs(motion.z) <= 0.008) return;
        PersonalityKeyBindings.SIT.setDown(false);
        if (PersonalityKeyBindings.SIT.isDown()) PersonalityKeyBindings.SIT.setDown(true);
    }
}

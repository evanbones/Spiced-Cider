package com.evandev.spicedcider.mixin.musictweaks;

import com.evandev.music_tweaks.client.music.MusicEventListener;
import com.evandev.music_tweaks.config.ModConfig;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("music_tweaks")
@Mixin(value = MusicEventListener.class, remap = false)
public class MusicToastPauseOnlyMixin {

    @WrapWithCondition(method = "onPlaySound", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/toasts/ToastComponent;addToast(Lnet/minecraft/client/gui/components/toasts/Toast;)V"))
    private boolean spicedcider$onlyInMenus(ToastComponent toasts, Toast toast) {
        if (!SpicedCiderConfig.clientOr(SpicedCiderConfig.CLIENT.musicToastPauseOnly, false) || !ModConfig.get().permanentToastInOptions) {
            return true;
        }
        Screen screen = Minecraft.getInstance().screen;
        return screen instanceof PauseScreen || screen instanceof OptionsScreen || screen instanceof OptionsSubScreen;
    }
}

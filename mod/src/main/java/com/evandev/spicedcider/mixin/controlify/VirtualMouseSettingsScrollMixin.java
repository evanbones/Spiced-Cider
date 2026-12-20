package com.evandev.spicedcider.mixin.controlify;

import com.evandev.spicedcider.client.options.SettingsScreen;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.mojang.blaze3d.platform.Window;
import dev.isxander.controlify.api.vmousesnapping.SnapPoint;
import dev.isxander.controlify.virtualmouse.VirtualMouseHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.navigation.ScreenAxis;
import net.minecraft.client.gui.navigation.ScreenDirection;
import org.joml.Vector2d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("controlify")
@Mixin(value = VirtualMouseHandler.class, remap = false)
public abstract class VirtualMouseSettingsScrollMixin {

    @Shadow
    private double targetX;

    @Shadow
    private double targetY;

    @Shadow
    public abstract void snapToPoint(SnapPoint snapPoint, org.joml.Vector2dc scaleFactor);

    @Inject(method = "snapInDirection", at = @At("HEAD"), cancellable = true)
    private void spicedcider$scrollSettings(ScreenDirection direction, CallbackInfo ci) {
        if (direction.getAxis() != ScreenAxis.VERTICAL || !(Minecraft.getInstance().screen instanceof SettingsScreen screen)) return;
        Window window = Minecraft.getInstance().getWindow();
        Vector2d scale = new Vector2d((double) window.getGuiScaledWidth() / window.getScreenWidth(), (double) window.getGuiScaledHeight() / window.getScreenHeight());
        int[] point = screen.revealSnap(targetX * scale.x, targetY * scale.y, direction == ScreenDirection.DOWN);
        if (point == null) return;
        snapToPoint(new SnapPoint(point[0], point[1], point[2]), scale);
        ci.cancel();
    }
}

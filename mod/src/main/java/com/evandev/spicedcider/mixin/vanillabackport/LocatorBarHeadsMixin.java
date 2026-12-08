package com.evandev.spicedcider.mixin.vanillabackport;

import com.blackgear.vanillabackport.client.api.modules.waypoints.LocatorBarRenderer;
import com.blackgear.vanillabackport.common.api.modules.waypoints.TrackedWaypoint;
import com.evandev.spicedcider.compat.vanillabackport.locatorheads.LocatorHeadRenderer;
import com.evandev.spicedcider.config.LocatorBarStyle;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("vanillabackport")
@Mixin(LocatorBarRenderer.class)
public class LocatorBarHeadsMixin {

    @WrapOperation(method = "lambda$renderWaypoints$6", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIFFIIII)V"))
    private void spicedcider$drawPlayerHead(GuiGraphics graphics, ResourceLocation sprite, int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight, Operation<Void> original, @Local(argsOnly = true) Entity camera, @Local(argsOnly = true) TrackedWaypoint waypoint) {
        boolean heads = SpicedCiderConfig.clientOr(SpicedCiderConfig.CLIENT.locatorBarStyle, LocatorBarStyle.DOT) == LocatorBarStyle.HEAD
                || Minecraft.getInstance().options.keyPlayerList.isDown();
        if (heads && LocatorHeadRenderer.render(graphics, waypoint, camera, x, y)) {
            return;
        }
        original.call(graphics, sprite, x, y, u, v, width, height, textureWidth, textureHeight);
    }
}

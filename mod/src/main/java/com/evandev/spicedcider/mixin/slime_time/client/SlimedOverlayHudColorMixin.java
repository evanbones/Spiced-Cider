package com.evandev.spicedcider.mixin.slime_time.client;

import com.evandev.spicedcider.client.slime.DyedSplatTextures;
import com.evandev.spicedcider.compat.slimetime.SplatColor;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.systems.RenderSystem;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.mehvahdjukaar.supplementaries.client.hud.SlimedOverlayHud;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("slime_time")
@IfModLoaded("supplementaries")
@Mixin(value = SlimedOverlayHud.class, remap = false)
public class SlimedOverlayHudColorMixin {

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/mehvahdjukaar/supplementaries/client/hud/SlimedOverlayHud;blit(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/resources/ResourceLocation;IIIFFFFII)V"))
    private void spicedcider$splatColor(SlimedOverlayHud hud, GuiGraphics graphics, ResourceLocation texture, int x, int y, int z, float u, float v, float width, float height, int textureWidth, int textureHeight, Operation<Void> original) {
        int color = SplatColor.get(Minecraft.getInstance().player);
        if (color == SplatColor.DEFAULT || !texture.equals(ModTextures.SLIME_GUI_OVERLAY)) {
            original.call(hud, graphics, texture, x, y, z, u, v, width, height, textureWidth, textureHeight);
            return;
        }
        float[] shader = RenderSystem.getShaderColor();
        graphics.setColor(FastColor.ARGB32.red(color) / 255.0F, FastColor.ARGB32.green(color) / 255.0F, FastColor.ARGB32.blue(color) / 255.0F, shader[3]);
        original.call(hud, graphics, DyedSplatTextures.gray(texture), x, y, z, u, v, width, height, textureWidth, textureHeight);
    }
}

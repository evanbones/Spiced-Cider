package com.evandev.spicedcider.mixin.controlify;

import com.evandev.spicedcider.client.gui.WheelLabel;
import com.evandev.spicedcider.compat.controlify.RadialAvailability;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.isxander.controlify.api.bind.RadialIcon;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import dev.isxander.controlify.gui.screen.RadialMenuScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.MultiLineLabel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("controlify")
@Mixin(targets = "dev.isxander.controlify.gui.screen.RadialMenuScreen$RadialButton", remap = false)
public class RadialButtonLabelMixin {

    @Shadow
    private RadialMenuScreen.RadialItem item;

    @Shadow
    @Final
    RadialMenuScreen this$0;

    @Unique
    private static final float spicedcider$UNAVAILABLE_SHADE = 0.4F;

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/MultiLineLabel;renderCentered(Lnet/minecraft/client/gui/GuiGraphics;II)V"))
    private void spicedcider$wheelLabel(MultiLineLabel label, GuiGraphics graphics, int x, int y, Operation<Void> original) {
        Font font = Minecraft.getInstance().font;
        float radius = ((RadialMenuScreenAccessor) this$0).spicedcider$radialRadius();
        float scale = WheelLabel.snap(WheelLabel.SCALE);
        int wrap = (int) ((radius - 19.0F) * 2.0F / scale) - 8;
        spicedcider$shaded(graphics, () -> WheelLabel.render(graphics, font, WheelLabel.split(font, item.name(), wrap), this$0.width / 2.0F, this$0.height / 2.0F, scale));
    }

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Ldev/isxander/controlify/api/bind/RadialIcon;draw(Lnet/minecraft/client/gui/GuiGraphics;IIF)V"))
    private void spicedcider$shadeIcon(RadialIcon icon, GuiGraphics graphics, int x, int y, float delta, Operation<Void> original) {
        spicedcider$shaded(graphics, () -> original.call(icon, graphics, x, y, delta));
    }

    @WrapMethod(method = "invoke")
    private boolean spicedcider$skipUnavailable(Operation<Boolean> original) {
        return spicedcider$available() && original.call();
    }

    @Unique
    private boolean spicedcider$available() {
        return !(item instanceof RadialItemRecordAccessor record) || RadialAvailability.available(record.spicedcider$id());
    }

    @Unique
    private void spicedcider$shaded(GuiGraphics graphics, Runnable draw) {
        if (spicedcider$available()) {
            draw.run();
            return;
        }
        graphics.flush();
        RenderSystem.setShaderColor(spicedcider$UNAVAILABLE_SHADE, spicedcider$UNAVAILABLE_SHADE, spicedcider$UNAVAILABLE_SHADE, 1.0F);
        draw.run();
        graphics.flush();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }
}

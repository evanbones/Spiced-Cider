package com.evandev.spicedcider.mixin.minecraft.client;

import com.evandev.spicedcider.client.models.armor.BronzeArmorModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(HumanoidArmorLayer.class)
public class HumanoidArmorLayerBronzeTrimMixin {
    @ModifyVariable(method = "renderTrim(Lnet/minecraft/core/Holder;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/item/armortrim/ArmorTrim;Lnet/minecraft/client/model/Model;Z)V",
            at = @At("HEAD"), argsOnly = true)
    private Model spicedcider$trimStandardShape(Model model) {
        return model instanceof BronzeArmorModel bronze && bronze.plain() != null ? bronze.plain() : model;
    }
}

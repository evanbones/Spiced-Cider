package com.evandev.spicedcider.mixin.neoforge;

import com.evandev.spicedcider.client.models.armor.BronzeArmor;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.ClientHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = ClientHooks.class, remap = false)
public class ClientHooksBronzeArmorMixin {
    @ModifyReturnValue(method = "getArmorTexture", at = @At("RETURN"))
    private static ResourceLocation spicedcider$bronzeArmor(ResourceLocation texture, Entity entity, ItemStack armor, ArmorMaterial.Layer layer, boolean innerModel, EquipmentSlot slot) {
        return BronzeArmor.texture(texture, entity, armor);
    }
}

package com.evandev.spicedcider.mixin.minecraft.client;

import com.evandev.spicedcider.client.fishing.GrapplingHookCast;
import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.renderer.item.ItemPropertyFunction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ItemProperties.class)
public class ItemPropertiesMixin {

    @ModifyVariable(method = "register(Lnet/minecraft/world/item/Item;Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/client/renderer/item/ClampedItemPropertyFunction;)V", at = @At("HEAD"), argsOnly = true)
    private static ClampedItemPropertyFunction spicedcider$grappleCastClamped(ClampedItemPropertyFunction original, Item item, ResourceLocation name) {
        if (!name.getPath().equals("cast")) return original;
        return (stack, level, entity, seed) -> {
            float value = original.unclampedCall(stack, level, entity, seed);
            return value == 0.0F && GrapplingHookCast.isCast(stack, entity) ? 1.0F : value;
        };
    }

    @ModifyVariable(method = "register(Lnet/minecraft/world/item/Item;Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/client/renderer/item/ItemPropertyFunction;)V", at = @At("HEAD"), argsOnly = true)
    private static ItemPropertyFunction spicedcider$grappleCast(ItemPropertyFunction original, Item item, ResourceLocation name) {
        if (!name.getPath().equals("cast")) return original;
        return (stack, level, entity, seed) -> {
            float value = original.call(stack, level, entity, seed);
            return value == 0.0F && GrapplingHookCast.isCast(stack, entity) ? 1.0F : value;
        };
    }
}

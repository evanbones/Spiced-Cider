package com.evandev.spicedcider.mixin.quark;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.content.item.musket.MusketItem;
import com.evandev.spicedcider.registry.ModItems;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.item.BowItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;

@IfModLoaded("quark")
@Mixin(targets = "org.violetmoon.quark.content.mobs.entity.Forgotten", remap = false)
public class ForgottenMusketMixin {

    @ModifyExpressionValue(method = "prepareEquipment", at = @At(value = "FIELD", target = "Lnet/minecraft/world/item/Items;BOW:Lnet/minecraft/world/item/Item;"))
    private Item spicedcider$musketInsteadOfBow(Item bow) {
        return SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.forgottenMuskets, false) ? ModItems.MUSKET.get() : bow;
    }

    @ModifyExpressionValue(method = "prepareEquipment", at = @At(value = "FIELD", target = "Lnet/minecraft/world/item/Items;IRON_SWORD:Lnet/minecraft/world/item/Item;"))
    private Item spicedcider$configuredSword(Item sword) {
        ResourceLocation id = ResourceLocation.tryParse(SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.forgottenSword, ""));
        return id == null ? sword : BuiltInRegistries.ITEM.getOptional(id).orElse(sword);
    }

    @WrapOperation(method = "tick", constant = @Constant(classValue = BowItem.class))
    private boolean spicedcider$musketIsTheRangedWeapon(Object item, Operation<Boolean> original) {
        return original.call(item) || item instanceof MusketItem;
    }
}

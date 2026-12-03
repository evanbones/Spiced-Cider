package com.evandev.spicedcider.mixin.spelunkery;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("spelunkery")
@Mixin(targets = "com.ordana.spelunkery.events.ModEvents", remap = false)
public class GrindstoneNoDiamondUpgradeMixin {

    @Unique
    private static final ResourceLocation spicedcider$REPAIR_TAG = ResourceLocation.fromNamespaceAndPath("spelunkery", "grindstone_repair_item");

    @WrapOperation(
            method = "disenchant",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/tags/TagKey;)Z", remap = true)
    )
    private static boolean spicedcider$noDiamondUpgrade(ItemStack stack, TagKey<Item> tag, Operation<Boolean> original) {
        if (spicedcider$REPAIR_TAG.equals(tag.location()) && SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.noDiamondGrindstones, false)) {
            return false;
        }
        return original.call(stack, tag);
    }
}

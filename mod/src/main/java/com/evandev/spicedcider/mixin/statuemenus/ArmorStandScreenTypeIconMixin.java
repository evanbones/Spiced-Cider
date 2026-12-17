package com.evandev.spicedcider.mixin.statuemenus;

import com.evandev.spicedcider.util.BronzeMenuIcons;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("statuemenus")
@Mixin(targets = "fuzs.statuemenus.api.v1.world.inventory.data.ArmorStandScreenType", remap = false)
public class ArmorStandScreenTypeIconMixin {

    @ModifyReturnValue(method = "getIcon", at = @At("RETURN"))
    private ItemStack spicedcider$bronzeIcon(ItemStack icon) {
        return BronzeMenuIcons.swap(icon);
    }
}

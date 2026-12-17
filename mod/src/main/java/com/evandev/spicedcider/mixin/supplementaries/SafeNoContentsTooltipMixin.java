package com.evandev.spicedcider.mixin.supplementaries;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.mehvahdjukaar.supplementaries.common.block.blocks.SafeBlock;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@IfModLoaded("supplementaries")
@Mixin(SafeBlock.class)
public class SafeNoContentsTooltipMixin {

    @WrapOperation(method = "appendHoverText", at = @At(value = "INVOKE", target = "Lnet/mehvahdjukaar/supplementaries/common/utils/ItemsUtil;addShulkerLikeTooltips(Lnet/minecraft/world/item/ItemStack;Ljava/util/List;)V"))
    private void spicedcider$hideContentsList(ItemStack stack, List<Component> tooltip, Operation<Void> original) {
    }
}

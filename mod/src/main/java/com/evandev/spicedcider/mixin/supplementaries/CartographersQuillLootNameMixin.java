package com.evandev.spicedcider.mixin.supplementaries;

import com.evandev.spicedcider.content.item.ExplorerMapNames;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.mehvahdjukaar.supplementaries.integration.quark.CartographersQuillItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@IfModLoaded("supplementaries")
@Mixin(value = CartographersQuillItem.class, remap = false)
public class CartographersQuillLootNameMixin {

    @Inject(method = "createMap", at = @At("RETURN"))
    private void spicedcider$keepLootName(ServerLevel level, BlockPos targetPos, ResourceLocation structure, ItemStack original, CallbackInfoReturnable<ItemStack> cir) {
        Component name = original.get(DataComponents.ITEM_NAME);
        if (!cir.getReturnValue().isEmpty() && ExplorerMapNames.isSpecificLootName(name)) {
            cir.getReturnValue().set(DataComponents.ITEM_NAME, name);
        }
    }
}

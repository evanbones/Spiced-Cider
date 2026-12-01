package com.evandev.spicedcider.mixin.reliablebackpacks;

import com.evandev.spicedcider.compat.reliablebackpacks.WornBackpackSlots;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@IfModLoaded("reliable_backpacks")
@IfModLoaded("emi")
@Mixin(targets = "dev.emi.emi.handler.InventoryRecipeHandler", remap = false)
public class EmiInventoryRecipeHandlerBackpackMixin {

    @ModifyReturnValue(method = "getInputSources(Lnet/minecraft/world/inventory/InventoryMenu;)Ljava/util/List;", at = @At("RETURN"))
    private List<Slot> spicedcider$addBackpackSlots(List<Slot> sources, InventoryMenu menu) {
        return WornBackpackSlots.withBackpack(menu, sources);
    }
}

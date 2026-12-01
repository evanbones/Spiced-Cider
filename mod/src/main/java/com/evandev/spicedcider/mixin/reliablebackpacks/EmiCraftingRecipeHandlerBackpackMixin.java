package com.evandev.spicedcider.mixin.reliablebackpacks;

import com.evandev.spicedcider.compat.reliablebackpacks.WornBackpackSlots;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@IfModLoaded("reliable_backpacks")
@IfModLoaded("emi")
@Mixin(targets = "dev.emi.emi.handler.CraftingRecipeHandler", remap = false)
public class EmiCraftingRecipeHandlerBackpackMixin {

    @ModifyReturnValue(method = "getInputSources(Lnet/minecraft/world/inventory/CraftingMenu;)Ljava/util/List;", at = @At("RETURN"))
    private List<Slot> spicedcider$addBackpackSlots(List<Slot> sources, CraftingMenu menu) {
        return WornBackpackSlots.withBackpack(menu, sources);
    }
}

package com.evandev.spicedcider.mixin.reliablebackpacks;

import com.evandev.spicedcider.compat.reliablebackpacks.WornBackpackSlots;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.StonecutterMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@IfModLoaded("reliable_backpacks")
@IfModLoaded("emi")
@Mixin(targets = "dev.emi.emi.handler.StonecuttingRecipeHandler", remap = false)
public class EmiStonecuttingRecipeHandlerBackpackMixin {

    @ModifyReturnValue(method = "getInputSources(Lnet/minecraft/world/inventory/StonecutterMenu;)Ljava/util/List;", at = @At("RETURN"))
    private List<Slot> spicedcider$addBackpackSlots(List<Slot> sources, StonecutterMenu menu) {
        return WornBackpackSlots.withBackpack(menu, sources);
    }
}

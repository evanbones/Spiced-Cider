package com.evandev.spicedcider.mixin.curios;

import com.evandev.spicedcider.compat.curios.CharmSlot;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("curios")
@Mixin(targets = "net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen$SlotWrapper")
public class CreativeSlotWrapperCharmMixin {
    @Shadow
    @Final
    Slot target;

    @ModifyReturnValue(method = "isActive", at = @At("RETURN"))
    private boolean spicedcider$hideCharmSlots(boolean original) {
        return original && !(this.target instanceof CharmSlot);
    }
}

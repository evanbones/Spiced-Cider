package com.evandev.spicedcider.mixin.echochest;

import com.evandev.spicedcider.mixin.minecraft.SlotPositionAccessor;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@IfModLoaded("echochest")
@Mixin(targets = "fuzs.echochest.world.inventory.EchoChestMenu")
public abstract class EchoChestMenuLayoutMixin extends AbstractContainerMenu {

    protected EchoChestMenuLayoutMixin() {
        super(null, 0);
    }

    @Inject(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/Container;Lnet/minecraft/world/inventory/ContainerData;)V", at = @At("TAIL"))
    private void spicedcider$hideBottleSlot(CallbackInfo ci) {
        for (int i = 0; i < this.slots.size(); i++) {
            Slot slot = this.slots.get(i);
            SlotPositionAccessor accessor = (SlotPositionAccessor) slot;
            if (i == 0) {
                accessor.spicedcider$setSlotX(-1000);
                accessor.spicedcider$setSlotY(-1000);
            } else if (i <= 24) {
                accessor.spicedcider$setSlotX(slot.x - 16);
            } else {
                accessor.spicedcider$setSlotY(slot.y - 2);
            }
        }
    }

    @Inject(method = "validBottleItem", at = @At("HEAD"), cancellable = true, remap = false)
    private static void spicedcider$noBottles(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }
}

package com.evandev.spicedcider.mixin.quark;

import com.evandev.spicedcider.compat.emi.EmiSlotSearch;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.violetmoon.quark.content.client.module.ChestSearchingModule;

@IfModLoaded("quark")
@Mixin(value = ChestSearchingModule.Client.class, remap = false)
public class ChestSearchingEmiMixin {
    @Inject(method = "namesMatch(Lnet/minecraft/world/item/ItemStack;Ljava/lang/String;)Z", at = @At("HEAD"), cancellable = true, require = 1)
    private void spicedcider$emiQuery(ItemStack stack, String search, CallbackInfoReturnable<Boolean> cir) {
        if (!ModList.get().isLoaded("emi")) return;
        Boolean result = EmiSlotSearch.test(stack, search);
        if (result != null) cir.setReturnValue(result);
    }

    @WrapOperation(
            method = "renderForeground",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;fill(IIIII)V"),
            require = 1
    )
    private void spicedcider$emiOverlay(GuiGraphics graphics, int x1, int y1, int x2, int y2, int color, Operation<Void> original) {
        if (ModList.get().isLoaded("emi") && EmiSlotSearch.highlight()) return;
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 300.0F);
        original.call(graphics, x1 - 1, y1 - 1, x1 + 17, y1 + 17, 0x77000000);
        graphics.pose().popPose();
    }
}

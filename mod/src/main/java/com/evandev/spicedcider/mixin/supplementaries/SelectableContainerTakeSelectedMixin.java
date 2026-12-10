package com.evandev.spicedcider.mixin.supplementaries;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.mehvahdjukaar.supplementaries.common.items.components.SelectableContainerContent;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@IfModLoaded("supplementaries")
@Mixin(value = SelectableContainerContent.Mut.class, remap = false)
public abstract class SelectableContainerTakeSelectedMixin {
    @Shadow
    @Final
    protected NonNullList<ItemStack> stacks;
    @Shadow
    protected int selectedSlot;

    @Shadow
    public abstract ItemStack extractItem(int slot, int amount, boolean simulate);

    @Shadow
    protected abstract void updateSelectedIfNeeded();

    @Inject(method = "tryRemovingOne", at = @At("HEAD"), cancellable = true)
    private void spicedcider$takeSelected(CallbackInfoReturnable<ItemStack> cir) {
        if (this.selectedSlot < 0 || this.selectedSlot >= this.stacks.size()) return;
        ItemStack selected = this.stacks.get(this.selectedSlot);
        if (selected.isEmpty()) return;
        ItemStack extracted = this.extractItem(this.selectedSlot, selected.getCount(), false);
        this.updateSelectedIfNeeded();
        cir.setReturnValue(extracted);
    }
}

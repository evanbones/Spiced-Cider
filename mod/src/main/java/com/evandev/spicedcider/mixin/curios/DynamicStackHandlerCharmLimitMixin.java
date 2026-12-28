package com.evandev.spicedcider.mixin.curios;

import com.evandev.spicedcider.registry.ModTags;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.spongepowered.asm.mixin.Mixin;

@IfModLoaded("curios")
@Mixin(targets = "top.theillusivec4.curios.common.inventory.DynamicStackHandler", remap = false)
public abstract class DynamicStackHandlerCharmLimitMixin extends ItemStackHandler {

    @Override
    protected int getStackLimit(int slot, ItemStack stack) {
        return stack.is(ModTags.Items.CHARMS) ? 1 : super.getStackLimit(slot, stack);
    }
}

package com.evandev.spicedcider.mixin.create;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@IfModLoaded("create")
@Mixin(targets = "com.simibubi.create.foundation.item.SmartInventory$SyncedStackHandler", remap = false)
public class SmartInventoryLargeStacksMixin {
    @Shadow
    private int stackSize;

    @ModifyConstant(method = "getSlotLimit", constant = @Constant(intValue = 64))
    private int spicedcider$raisedLimit(int limit) {
        return this.stackSize > limit ? Integer.MAX_VALUE : limit;
    }
}

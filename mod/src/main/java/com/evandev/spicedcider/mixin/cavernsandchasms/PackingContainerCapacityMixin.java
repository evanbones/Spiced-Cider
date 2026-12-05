package com.evandev.spicedcider.mixin.cavernsandchasms;

import com.evandev.spicedcider.compat.cavernsandchasms.PackingContainers;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.teamabnormals.caverns_and_chasms.common.item.component.PackingContainerContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@IfModLoaded("caverns_and_chasms")
@Mixin(PackingContainerContents.class)
public abstract class PackingContainerCapacityMixin {
    @ModifyConstant(method = "getWeight", constant = @Constant(intValue = 8))
    private static int spicedcider$stacks(int stacks) {
        return PackingContainers.STACKS;
    }
}

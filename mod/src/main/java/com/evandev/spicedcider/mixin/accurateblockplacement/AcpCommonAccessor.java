package com.evandev.spicedcider.mixin.accurateblockplacement;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@IfModLoaded("accurateblockplacement")
@Mixin(targets = "com.clayborn.accurateblockplacement.ACPCommon", remap = false)
public interface AcpCommonAccessor {
    @Accessor("isAccurateBlockPlacementEnabled")
    static boolean spicedcider$isEnabled() {
        throw new AssertionError();
    }

    @Accessor("disableNormalItemUse")
    static Boolean spicedcider$getDisableNormalItemUse() {
        throw new AssertionError();
    }

    @Accessor("disableNormalItemUse")
    static void spicedcider$setDisableNormalItemUse(Boolean value) {
        throw new AssertionError();
    }
}

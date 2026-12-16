package com.evandev.spicedcider.mixin.emi.client;

import com.evandev.spicedcider.compat.emi.EmiSubpanelScroll;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@IfModLoaded("emi")
@Mixin(targets = "dev.emi.emi.screen.EmiScreenManager$ScreenSpace", remap = false)
public class EmiScreenSpaceScrollMixin implements EmiSubpanelScroll.Subpanel {
    @Unique
    private boolean spicedcider$subpanel;

    @Override
    public void spicedcider$markSubpanel() {
        this.spicedcider$subpanel = true;
    }

    @Override
    public boolean spicedcider$isSubpanel() {
        return this.spicedcider$subpanel;
    }
}

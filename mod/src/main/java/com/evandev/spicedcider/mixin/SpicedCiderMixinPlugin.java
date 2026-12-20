package com.evandev.spicedcider.mixin;

import com.evandev.spicedcider.config.LogReconfiguration;
import com.evandev.spicedcider.util.MixinClassNodeWarmup;
import com.moulberry.mixinconstraints.ConstraintsMixinPlugin;
import net.neoforged.fml.loading.FMLEnvironment;

public class SpicedCiderMixinPlugin extends ConstraintsMixinPlugin {
    private static final String WINDFX = "com.evandev.spicedcider.mixin.windfx.";

    @Override
    public void onLoad(String mixinPackage) {
        super.onLoad(mixinPackage);
        MixinClassNodeWarmup.install();
        LogReconfiguration.run();
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (mixinClassName.startsWith(WINDFX) && !windFxAllowed()) return false;
        return super.shouldApplyMixin(targetClassName, mixinClassName);
    }

    private static boolean windFxAllowed() {
        return FMLEnvironment.dist.isClient();
    }
}

package com.evandev.spicedcider.mixin.reliableadvancements;

import com.evandev.reliable_advancements.gui.EnhancedAdvancementWidget;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@IfModLoaded("reliable_advancements")
@Mixin(value = EnhancedAdvancementWidget.class, remap = false)
public interface EnhancedAdvancementWidgetAccessor {

    @Invoker("drawX")
    int spicedcider$drawX();
}

package com.evandev.spicedcider.mixin.controlify;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@IfModLoaded("controlify")
@Mixin(targets = "dev.isxander.controlify.gui.screen.RadialItems$RadialItemRecord", remap = false)
public interface RadialItemRecordAccessor {

    @Accessor("id")
    ResourceLocation spicedcider$id();
}

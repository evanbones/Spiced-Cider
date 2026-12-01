package com.evandev.spicedcider.mixin.minecraft.client;

import net.minecraft.client.model.geom.builders.CubeDeformation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(CubeDeformation.class)
public interface CubeDeformationAccessor {
    @Accessor("growX")
    float spicedcider$growX();

    @Accessor("growY")
    float spicedcider$growY();

    @Accessor("growZ")
    float spicedcider$growZ();
}

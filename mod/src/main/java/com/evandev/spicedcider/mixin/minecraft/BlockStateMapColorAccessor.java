package com.evandev.spicedcider.mixin.minecraft;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BlockBehaviour.BlockStateBase.class)
public interface BlockStateMapColorAccessor {
    @Mutable
    @Accessor("mapColor")
    void spicedcider$setMapColor(MapColor mapColor);
}

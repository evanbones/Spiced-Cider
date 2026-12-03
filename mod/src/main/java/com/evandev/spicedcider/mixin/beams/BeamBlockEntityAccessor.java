package com.evandev.spicedcider.mixin.beams;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.syl.beams.blockentities.BeamBlockEntity;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@IfModLoaded("beams")
@Mixin(value = BeamBlockEntity.class, remap = false)
public interface BeamBlockEntityAccessor {
    @Accessor("capturedAnchorPos")
    BlockPos spicedcider$capturedAnchorPos();
}

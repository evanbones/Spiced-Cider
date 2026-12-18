package com.evandev.spicedcider.mixin.bountifulfares;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

@IfModLoaded("bountifulfares")
@Mixin(targets = "net.hecco.bountifulfares.definition.block.custom.FeldsparLanternBlock")
public class FeldsparLanternLightMixin {

    public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
        return state.getLightEmission() > 0 ? 12 : 0;
    }
}

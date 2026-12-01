package com.evandev.spicedcider.mixin.polytone;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import dev.tazer.offgrid.world.EffectOffset;
import dev.tazer.offgrid.world.OverlayContext;
import net.mehvahdjukaar.polytone.content.block.TickSource;
import net.mehvahdjukaar.polytone.content.particle.BlockParticleEmitter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

@IfModLoaded("polytone")
@IfModLoaded("offgrid")
@Mixin(value = BlockParticleEmitter.class, remap = false)
public class BlockParticleEmitterOffgridMixin {

    @WrapMethod(method = "tick")
    private void spicedcider$followOffgridOffset(Level level, BlockPos pos, BlockState state, TickSource source, Operation<Void> original) {
        if (OverlayContext.current() != null) {
            original.call(level, pos, state, source);
            return;
        }
        EffectOffset.run(EffectOffset.forBlock(level, pos, state), () -> original.call(level, pos, state, source));
    }
}

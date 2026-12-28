package com.evandev.spicedcider.mixin.polytone;

import com.evandev.spicedcider.compat.polytone.OverlayParticle;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import dev.tazer.offgrid.api.OffgridApi;
import dev.tazer.offgrid.api.OverlayBlock;
import net.mehvahdjukaar.polytone.common.expressions.proxies.PositionalProxy;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@IfModLoaded("polytone")
@IfModLoaded("offgrid")
@Mixin(value = PositionalProxy.class, remap = false)
public class PositionalProxyOverlayMixin {

    @Inject(method = "getStateInternal", at = @At("HEAD"), cancellable = true)
    private void spicedcider$overlayState(CallbackInfoReturnable<BlockState> cir) {
        if (!((Object) this instanceof ParticleProxyAccessor proxy)) return;
        if (!(proxy.spicedcider$particle() instanceof OverlayParticle particle)) return;
        BlockPos host = particle.spicedcider$overlayHost();
        if (host == null) return;
        OverlayBlock overlay = OffgridApi.getOverlay(proxy.spicedcider$level(), host, particle.spicedcider$overlayId());
        cir.setReturnValue(overlay == null ? Blocks.AIR.defaultBlockState() : overlay.getState());
    }
}

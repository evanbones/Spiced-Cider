package com.evandev.spicedcider.mixin.polytone;

import com.evandev.spicedcider.compat.polytone.OverlayParticle;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import dev.tazer.offgrid.world.OverlayContext;
import net.mehvahdjukaar.polytone.content.particle.custom.CustomParticleInstance;
import net.minecraft.core.BlockPos;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("polytone")
@IfModLoaded("offgrid")
@Mixin(value = CustomParticleInstance.class, remap = false)
public class CustomParticleInstanceOverlayMixin implements OverlayParticle {
    @Unique
    @Nullable
    private BlockPos spicedcider$host;
    @Unique
    private int spicedcider$overlay;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void spicedcider$rememberOverlay(CallbackInfo ci) {
        OverlayContext.Frame frame = OverlayContext.current();
        if (frame == null || frame.getOverlay() == null) return;
        spicedcider$host = frame.getHost().immutable();
        spicedcider$overlay = frame.getOverlay().getId();
    }

    @Override
    @Nullable
    public BlockPos spicedcider$overlayHost() {
        return spicedcider$host;
    }

    @Override
    public int spicedcider$overlayId() {
        return spicedcider$overlay;
    }
}

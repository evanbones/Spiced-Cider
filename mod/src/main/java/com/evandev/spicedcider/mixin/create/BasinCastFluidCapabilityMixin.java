package com.evandev.spicedcider.mixin.create;

import com.evandev.spicedcider.compat.create.BasinCastFluidHandler;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@IfModLoaded("create")
@Mixin(value = BasinBlockEntity.class, remap = false)
public class BasinCastFluidCapabilityMixin {
    @Shadow
    protected IFluidHandler fluidCapability;

    @Inject(method = "addBehaviours", at = @At("TAIL"))
    private void spicedcider$exposeCastFluid(List<BlockEntityBehaviour> behaviours, CallbackInfo ci) {
        fluidCapability = new BasinCastFluidHandler((BasinBlockEntity) (Object) this, fluidCapability);
    }
}

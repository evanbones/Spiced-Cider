package com.evandev.spicedcider.mixin.snowyspirit;

import com.evandev.spicedcider.compat.snowyspirit.GlowLightsLevel;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@IfModLoaded("snowyspirit")
@IfModLoaded("supplementaries")
@Mixin(targets = "net.mehvahdjukaar.snowyspirit.integration.supp.RopedGlowLightsBlock", remap = false)
public abstract class RopedGlowLightsBlockLightMixin {
    @ModifyArg(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/mehvahdjukaar/supplementaries/common/block/blocks/RopeBlock;<init>(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)V"))
    private static BlockBehaviour.Properties spicedcider$brighterGlowLights(BlockBehaviour.Properties properties) {
        return GlowLightsLevel.apply(properties);
    }
}

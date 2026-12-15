package com.evandev.spicedcider.mixin.snowyspirit;

import com.evandev.spicedcider.compat.snowyspirit.GlowLightsLevel;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@IfModLoaded("snowyspirit")
@Mixin(targets = "net.mehvahdjukaar.snowyspirit.common.block.GlowLightsWallBlock", remap = false)
public abstract class GlowLightsWallBlockLightMixin {
    @ModifyArg(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/MultifaceBlock;<init>(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)V"))
    private static BlockBehaviour.Properties spicedcider$brighterGlowLights(BlockBehaviour.Properties properties) {
        return GlowLightsLevel.apply(properties);
    }
}

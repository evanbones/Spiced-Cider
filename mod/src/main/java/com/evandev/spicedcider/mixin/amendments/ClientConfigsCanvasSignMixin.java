package com.evandev.spicedcider.mixin.amendments;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.mehvahdjukaar.amendments.configs.ClientConfigs;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Supplier;

@IfModLoaded("amendments")
@IfModLoaded("farmersdelight")
@Mixin(value = ClientConfigs.class, remap = false)
public class ClientConfigsCanvasSignMixin {
    @Shadow
    @Final
    public static Supplier<Boolean> PIXEL_CONSISTENT_SIGNS;

    @Inject(method = "isPixelConsistentSign", at = @At("RETURN"), cancellable = true)
    private static void spicedcider$canvasSigns(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() || !(state.getBlock() instanceof SignBlock) || !PIXEL_CONSISTENT_SIGNS.get()) return;
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        if (id.getNamespace().equals("farmersdelight") && id.getPath().contains("canvas_")) cir.setReturnValue(true);
    }
}

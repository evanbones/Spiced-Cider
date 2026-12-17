package com.evandev.spicedcider.mixin.fieldguide;

import com.evandev.spicedcider.compat.fieldguide.client.ScanFoliageSway;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@IfModLoaded("fieldguide")
@Mixin(targets = "com.evandev.fieldguide.client.render.ScanOverlayRenderer", remap = false)
public class ScanShellWindSwayMixin {
    @WrapOperation(
            method = "renderBlockModelAsShell",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/model/BakedModel;getQuads(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;Lnet/minecraft/util/RandomSource;)Ljava/util/List;")
    )
    private static List<BakedQuad> spicedcider$followWind(BakedModel model, BlockState state, Direction side, RandomSource random,
                                                         Operation<List<BakedQuad>> original, @Local(argsOnly = true) BlockPos pos) {
        return ScanFoliageSway.sway(original.call(model, state, side, random), state, pos, side);
    }
}

package com.evandev.spicedcider.mixin.nomansland;

import com.evandev.spicedcider.content.worldgen.StructureClearance;
import com.farcr.nomansland.common.world.feature.CragRockFeature;
import com.farcr.nomansland.common.world.feature.CragRockFeatureConfiguration;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@IfModLoaded("nomansland")
@Mixin(CragRockFeature.class)
public class CragRockStructureClearanceMixin {
    @Unique
    private static final int cider$SPREAD = 9;
    @Unique
    private static final int cider$BELOW = 12;

    @WrapMethod(method = "place")
    private boolean spicedcider$avoidStructures(FeaturePlaceContext<CragRockFeatureConfiguration> context, Operation<Boolean> original) {
        BlockPos origin = context.origin();
        CragRockFeatureConfiguration config = context.config();
        int above = config.height().getMaxValue() + Mth.ceil(config.noiseStrength().getMaxValue()) + 4;
        BoundingBox box = new BoundingBox(origin.getX() - cider$SPREAD, origin.getY() - cider$BELOW, origin.getZ() - cider$SPREAD,
                origin.getX() + cider$SPREAD, origin.getY() + above, origin.getZ() + cider$SPREAD);
        if (StructureClearance.intersectsStructure(context.level(), box)) return false;
        return original.call(context);
    }
}

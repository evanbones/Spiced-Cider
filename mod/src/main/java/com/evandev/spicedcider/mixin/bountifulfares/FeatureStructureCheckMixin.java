package com.evandev.spicedcider.mixin.bountifulfares;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.hecco.bountifulfares.definition.world.leaves_growth.LeavesGrowthFeature;
import net.hecco.bountifulfares.definition.world.wild_vine_feature.WildVineFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Map;

@IfModLoaded("bountifulfares")
@Mixin(value = {LeavesGrowthFeature.class, WildVineFeature.class}, remap = false)
public class FeatureStructureCheckMixin {

    @WrapOperation(
            method = {"placePlant", "placeVine"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/StructureManager;getAllStructuresAt(Lnet/minecraft/core/BlockPos;)Ljava/util/Map;")
    )
    private Map<Structure, LongSet> spicedcider$readStructuresFromRegion(StructureManager manager, BlockPos pos, Operation<Map<Structure, LongSet>> original,
                                                                         @Local(argsOnly = true) WorldGenLevel level) {
        if (level instanceof WorldGenRegion region && region.hasChunk(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()))) {
            return original.call(manager.forWorldGenRegion(region), pos);
        }
        return original.call(manager, pos);
    }
}

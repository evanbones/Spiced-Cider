package com.evandev.spicedcider.mixin.supplementaries;

import com.evandev.spicedcider.entities.pathfinder.PathfinderQuills;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.mehvahdjukaar.supplementaries.common.worldgen.LocatedStructure;
import net.mehvahdjukaar.supplementaries.integration.quark.CartographersQuillItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("supplementaries")
@Mixin(value = CartographersQuillItem.class, remap = false)
public class CartographersQuillFamilySearchMixin {

    @WrapOperation(method = "doSearch", at = @At(value = "INVOKE", target = "Lnet/mehvahdjukaar/supplementaries/common/worldgen/StructureLocator;findNearestStructure(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/HolderSet;Lnet/minecraft/core/BlockPos;IZIZ)Lnet/mehvahdjukaar/supplementaries/common/worldgen/LocatedStructure;"))
    private static LocatedStructure spicedcider$searchFamily(ServerLevel level, HolderSet<Structure> targets, BlockPos pos, int radius, boolean skipKnown, int searches, boolean flag, Operation<LocatedStructure> original) {
        HolderSet<Structure> family = PathfinderQuills.searchTargets(level, targets);
        return original.call(level, family, pos, radius, skipKnown, Math.max(searches, family.size()), flag);
    }
}

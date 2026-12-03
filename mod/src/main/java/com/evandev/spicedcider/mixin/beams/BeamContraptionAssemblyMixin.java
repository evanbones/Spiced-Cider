package com.evandev.spicedcider.mixin.beams;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.simibubi.create.api.contraption.BlockMovementChecks;
import com.simibubi.create.content.contraptions.Contraption;
import com.syl.beams.blockentities.BeamBlockEntity;
import com.syl.beams.blocks.beam.BeamAnchorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import org.apache.commons.lang3.tuple.Pair;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Queue;
import java.util.Set;

@IfModLoaded("beams")
@IfModLoaded("create")
@Mixin(value = Contraption.class, remap = false)
public abstract class BeamContraptionAssemblyMixin {
    @WrapOperation(method = "moveBlock", at = @At(value = "INVOKE", target = "Lcom/simibubi/create/api/contraption/BlockMovementChecks;isBlockAttachedTowards(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;)Z"))
    private boolean spicedcider$dragBeamAnchors(BlockState state, Level level, BlockPos pos, Direction direction, Operation<Boolean> original) {
        return state.getBlock() instanceof BeamAnchorBlock || original.call(state, level, pos, direction);
    }

    @WrapOperation(method = "moveBlock", at = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/contraptions/Contraption;capture(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)Lorg/apache/commons/lang3/tuple/Pair;"))
    private Pair<StructureBlockInfo, BlockEntity> spicedcider$followBeamPartners(Contraption contraption, Level level, BlockPos pos, Operation<Pair<StructureBlockInfo, BlockEntity>> original,
                                                                                  @Local(argsOnly = true) Queue<BlockPos> frontier, @Local(argsOnly = true) Set<BlockPos> visited) {
        Pair<StructureBlockInfo, BlockEntity> captured = original.call(contraption, level, pos);
        if (level.getBlockEntity(pos) instanceof BeamBlockEntity beam) {
            for (BeamBlockEntity.BeamLink link : beam.getLinks()) {
                if (link.partnerPos != null && !visited.contains(link.partnerPos) && !frontier.contains(link.partnerPos)) frontier.add(link.partnerPos);
            }
        }
        return captured;
    }
}

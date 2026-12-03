package com.evandev.spicedcider.mixin.beams;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.syl.beams.blockentities.BeamBlockEntity;
import com.syl.beams.compat.create.CreateCompatLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("beams")
@IfModLoaded("create")
@Mixin(value = CreateCompatLoader.class, remap = false)
public abstract class BeamContraptionRotationMixin {
    @WrapOperation(method = "lambda$init$0", at = @At(value = "INVOKE", target = "Lcom/syl/beams/blockentities/BeamBlockEntity;reconcilePositionAfterExternalMove()V"))
    private static void spicedcider$rotateLinks(BeamBlockEntity beam, Operation<Void> original, BlockEntity blockEntity, StructureTransform transform) {
        BlockPos captured = ((BeamBlockEntityAccessor) beam).spicedcider$capturedAnchorPos();
        if (captured != null && transform.rotationAxis != null) {
            Vec3 origin = Vec3.atLowerCornerOf(captured);
            for (BeamBlockEntity.BeamLink link : beam.getLinks()) {
                if (link.selfVec != null) link.selfVec = origin.add(transform.applyWithoutOffset(link.selfVec.subtract(origin)));
                if (link.otherVec != null) link.otherVec = origin.add(transform.applyWithoutOffset(link.otherVec.subtract(origin)));
                if (link.partnerPos != null) {
                    Vec3 center = transform.applyWithoutOffset(Vec3.atCenterOf(link.partnerPos.subtract(captured)));
                    link.partnerPos = captured.offset(BlockPos.containing(center));
                }
            }
        }
        original.call(beam);
    }
}

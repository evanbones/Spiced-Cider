package com.evandev.spicedcider.mixin.cavernsandchasms.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.teamabnormals.caverns_and_chasms.client.model.RollerDoorRenderer;
import com.teamabnormals.caverns_and_chasms.common.block.entity.holdable.MovingDoorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("caverns_and_chasms")
@Mixin(value = RollerDoorRenderer.class, remap = false)
public abstract class RollerDoorRendererStateMixin {
    @WrapOperation(method = "render(Lcom/teamabnormals/caverns_and_chasms/common/block/entity/holdable/MovingDoorBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;", remap = true))
    private BlockState spicedcider$ownState(Level level, BlockPos pos, Operation<BlockState> original, MovingDoorBlockEntity door) {
        return door.getBlockState();
    }
}

package com.evandev.spicedcider.mixin.create;

import com.evandev.spicedcider.compat.create.framedpipe.FramedPipeBlock;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.simibubi.create.content.fluids.pipes.EncasedPipeBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.FrameBlock;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@IfModLoaded("create")
@IfModLoaded("supplementaries")
@Mixin(targets = "com.simibubi.create.content.fluids.pipes.FluidPipeBlockEntity$StandardPipeFluidTransportBehaviour", remap = false)
public class FramedPipeRimAttachmentMixin {
    @ModifyVariable(method = "getRenderedRimAttachment", at = @At("HEAD"), argsOnly = true)
    private BlockState spicedcider$renderAsPlainPipe(BlockState state) {
        if (!(state.getBlock() instanceof FramedPipeBlock) || state.getValue(FrameBlock.HAS_BLOCK)) return state;
        return EncasedPipeBlock.transferSixWayProperties(state, BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath("create", "fluid_pipe")).defaultBlockState());
    }
}

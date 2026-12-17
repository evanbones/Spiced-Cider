package com.evandev.spicedcider.mixin.modulation;

import com.evandev.spicedcider.entities.lumberjackdwarf.LumberjackDwarf;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("modulation")
@Mixin(value = Entity.class, priority = 1500)
public abstract class EntityLeafDragDwarfMixin {

    @Inject(method = "modulation$applyLeafDrag", at = @At("HEAD"), cancellable = true, remap = false)
    private void spicedcider$dwarvesSlipThroughLeaves(BlockState state, Level level, BlockPos pos, CallbackInfo ci) {
        if ((Object) this instanceof LumberjackDwarf) {
            ci.cancel();
        }
    }
}

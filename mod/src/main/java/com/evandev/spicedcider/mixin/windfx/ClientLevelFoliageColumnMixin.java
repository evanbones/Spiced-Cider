package com.evandev.spicedcider.mixin.windfx;

import com.evandev.spicedcider.client.windfx.foliage.FoliageColumns;
import com.evandev.spicedcider.client.windfx.state.WindFxExposure;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public abstract class ClientLevelFoliageColumnMixin {
    @Inject(method = "sendBlockUpdated", at = @At("HEAD"))
    private void spicedcider$invalidateFoliageColumn(BlockPos pos, BlockState oldState, BlockState newState, int flags, CallbackInfo ci) {
        FoliageColumns.onBlockChanged(pos);
        WindFxExposure.onBlockChanged(pos);
    }
}

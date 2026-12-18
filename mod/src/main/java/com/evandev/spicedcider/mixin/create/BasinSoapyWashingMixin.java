package com.evandev.spicedcider.mixin.create;

import com.evandev.spicedcider.compat.create.BasinWashing;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("create")
@Mixin(value = BasinBlockEntity.class, remap = false)
public class BasinSoapyWashingMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void spicedcider$fullStacks(BlockEntityType<?> type, BlockPos pos, BlockState state, CallbackInfo ci) {
        BasinBlockEntity basin = (BasinBlockEntity) (Object) this;
        basin.inputInventory.withMaxStackSize(1024);
        basin.getOutputInventory().withMaxStackSize(1024);
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void spicedcider$washInBasin(CallbackInfo ci) {
        BasinWashing.tick((BasinBlockEntity) (Object) this);
    }
}

package com.evandev.spicedcider.mixin.accurateblockplacement;

import com.evandev.spicedcider.compat.accurateblockplacement.InteractiveBlocks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("accurateblockplacement")
@Mixin(Minecraft.class)
public class InteractiveBlockRepeatUseMixin {
    @Shadow
    @Nullable
    public HitResult hitResult;

    @Shadow
    @Nullable
    public ClientLevel level;

    @Shadow
    @Nullable
    public LocalPlayer player;

    @WrapOperation(method = "handleKeybinds", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;startUseItem()V"))
    private void spicedcider$allowRepeatOnInteractiveBlock(Minecraft minecraft, Operation<Void> original) {
        Boolean disabled = AcpCommonAccessor.spicedcider$getDisableNormalItemUse();
        if (!Boolean.TRUE.equals(disabled) || !this.spicedcider$targetsInteractiveBlock()) {
            original.call(minecraft);
            return;
        }
        AcpCommonAccessor.spicedcider$setDisableNormalItemUse(false);
        try {
            original.call(minecraft);
        } finally {
            AcpCommonAccessor.spicedcider$setDisableNormalItemUse(disabled);
        }
    }

    @Unique
    private boolean spicedcider$targetsInteractiveBlock() {
        if (this.level == null || this.player == null || this.player.isSecondaryUseActive()) {
            return false;
        }
        if (!(this.hitResult instanceof BlockHitResult blockHit) || blockHit.getType() != HitResult.Type.BLOCK) {
            return false;
        }
        return InteractiveBlocks.isInteractive(this.level.getBlockState(blockHit.getBlockPos()).getBlock());
    }
}

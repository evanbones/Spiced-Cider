package com.evandev.spicedcider.mixin.accurateblockplacement;

import com.evandev.spicedcider.compat.accurateblockplacement.PlacementAssist;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("accurateblockplacement")
@IfModLoaded("quark")
@Mixin(Minecraft.class)
public class MinecraftPlacementAssistMixin {
    @WrapOperation(method = "handleKeybinds", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;startUseItem()V", ordinal = 0))
    private void spicedcider$trackClickPlacement(Minecraft minecraft, Operation<Void> original) {
        PlacementAssist.use(minecraft, () -> original.call(minecraft));
    }

    @WrapOperation(method = "handleKeybinds", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;startUseItem()V", ordinal = 1))
    private void spicedcider$skipBlindRepeat(Minecraft minecraft, Operation<Void> original) {
        if (!PlacementAssist.suppressRepeat(minecraft)) original.call(minecraft);
    }
}

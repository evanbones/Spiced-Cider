package com.evandev.spicedcider.mixin.manuallabour;

import com.evandev.manual_labour.client.renderer.MortarRenderer;
import com.evandev.manual_labour.compat.create.BasinStirClientState;
import com.evandev.manual_labour.content.block.entity.AbstractMortarBlockEntity;
import com.evandev.spicedcider.util.WorkSpeed;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@IfModLoaded("manual_labour")
@Mixin(MortarRenderer.class)
public class MortarRendererHasteMixin {
    @ModifyArg(method = "render", index = 3, at = @At(value = "INVOKE", target = "Lcom/evandev/manual_labour/client/renderer/MortarRenderer;renderPestleGrinding(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V"))
    private float spicedcider$hastePestle(float time, @Local(argsOnly = true) AbstractMortarBlockEntity mortar) {
        return time * ((WorkSpeed) mortar).spicedcider$workSpeed();
    }

    @ModifyExpressionValue(method = "render", at = @At(value = "INVOKE", target = "Lcom/evandev/manual_labour/compat/create/BasinStirClientState;getOrCreate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/item/ItemStack;)Lcom/evandev/manual_labour/compat/create/BasinStirClientState$StirState;"))
    private BasinStirClientState.StirState spicedcider$hasteLadle(BasinStirClientState.StirState state, @Local(argsOnly = true) AbstractMortarBlockEntity mortar) {
        ((WorkSpeed) state).spicedcider$setWorkSpeed(((WorkSpeed) mortar).spicedcider$workSpeed());
        return state;
    }
}

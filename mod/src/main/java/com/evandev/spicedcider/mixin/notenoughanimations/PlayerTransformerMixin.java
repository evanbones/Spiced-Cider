package com.evandev.spicedcider.mixin.notenoughanimations;

import com.evandev.spicedcider.entities.horse.ReinSway;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.model.PlayerModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("notenoughanimations")
@Mixin(targets = "dev.tr7zw.notenoughanimations.logic.PlayerTransformer", remap = false)
public class PlayerTransformerMixin {

    @Inject(method = "updateModel", at = @At("TAIL"))
    private void spicedcider$swayReins(CallbackInfo ci, @Local(argsOnly = true) PlayerModel<?> model) {
        ReinSway.apply(model);
    }
}

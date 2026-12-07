package com.evandev.spicedcider.mixin.create;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.createmod.catnip.outliner.Outline;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("create")
@Mixin(targets = "com.simibubi.create.content.contraptions.glue.SuperGlueSelectionHandler", remap = false)
public class SuperGlueHoneyOutlineMixin {

    @WrapOperation(method = {"tick", "confirm"}, at = @At(value = "INVOKE", target = "Lnet/createmod/catnip/outliner/Outline$OutlineParams;colored(I)Lnet/createmod/catnip/outliner/Outline$OutlineParams;"))
    private Outline.OutlineParams spicedcider$honeyColor(Outline.OutlineParams params, int color, Operation<Outline.OutlineParams> original) {
        if (SpicedCiderConfig.clientOr(SpicedCiderConfig.CLIENT.honeySuperGlue, false)) {
            color = switch (color) {
                case 0x4D9162 -> 0xA8681C;
                case 0x68C586 -> 0xF0B13A;
                case 0xB5F2C6 -> 0xFADB8C;
                default -> color;
            };
        }
        return original.call(params, color);
    }
}

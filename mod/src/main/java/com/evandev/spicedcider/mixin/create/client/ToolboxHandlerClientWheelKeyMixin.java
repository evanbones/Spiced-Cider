package com.evandev.spicedcider.mixin.create.client;

import com.evandev.spicedcider.client.ItemWheelKey;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.simibubi.create.AllKeys;
import com.simibubi.create.content.equipment.toolbox.ToolboxHandlerClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("create")
@Mixin(value = ToolboxHandlerClient.class, remap = false)
public class ToolboxHandlerClientWheelKeyMixin {

    @WrapOperation(method = "onKeyInput", at = @At(value = "INVOKE", target = "Lcom/simibubi/create/AllKeys;doesModifierAndCodeMatch(I)Z"))
    private static boolean spicedcider$openWithWheelKey(AllKeys key, int keyCode, Operation<Boolean> original) {
        return original.call(key, keyCode) || ItemWheelKey.opensToolboxes(keyCode);
    }
}

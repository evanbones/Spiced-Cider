package com.evandev.spicedcider.mixin.create.client;

import com.evandev.spicedcider.client.ItemWheelKey;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.InputConstants;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.simibubi.create.content.equipment.toolbox.RadialToolboxMenu;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("create")
@Mixin(value = RadialToolboxMenu.class, remap = false)
public class RadialToolboxMenuWheelKeyMixin {

    @WrapOperation(method = "keyReleased", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;isActiveAndMatches(Lcom/mojang/blaze3d/platform/InputConstants$Key;)Z"))
    private boolean spicedcider$closeOnWheelKey(KeyMapping mapping, InputConstants.Key key, Operation<Boolean> original) {
        return original.call(mapping, key) || ItemWheelKey.matches(key);
    }
}

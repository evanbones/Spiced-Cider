package com.evandev.spicedcider.mixin.milkyway;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("milky_way")
@Mixin(targets = "com.davigj.milky_way.core.other.MWEvents", remap = false)
public class MilkingServerConfigMixin {

    @WrapOperation(method = "tryMilkEntity", at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/common/ModConfigSpec$ConfigValue;get()Ljava/lang/Object;"))
    private static Object spicedcider$skipClientConfigOnServer(ModConfigSpec.ConfigValue<?> value, Operation<Object> original) {
        return FMLEnvironment.dist.isDedicatedServer() ? Boolean.FALSE : original.call(value);
    }
}

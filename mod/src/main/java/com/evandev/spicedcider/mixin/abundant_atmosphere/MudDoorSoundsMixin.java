package com.evandev.spicedcider.mixin.abundant_atmosphere;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.sounds.SoundEvents;
import net.sheddmer.abundant_atmosphere.common.init.AABlockSetTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

@IfModLoaded("abundant_atmosphere")
@Mixin(value = AABlockSetTypes.class, remap = false)
public class MudDoorSoundsMixin {

    @ModifyExpressionValue(method = "<clinit>", at = {
            @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/registries/DeferredHolder;get()Ljava/lang/Object;", ordinal = 0, slice = "mud"),
            @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/registries/DeferredHolder;get()Ljava/lang/Object;", ordinal = 2, slice = "mud")
    }, slice = @Slice(id = "mud", from = @At(value = "CONSTANT", args = "stringValue=abundant_atmosphere:mud_door")))
    private static Object spicedcider$mudCloses(Object original) {
        return SoundEvents.PACKED_MUD_PLACE;
    }

    @ModifyExpressionValue(method = "<clinit>", at = {
            @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/registries/DeferredHolder;get()Ljava/lang/Object;", ordinal = 1, slice = "mud"),
            @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/registries/DeferredHolder;get()Ljava/lang/Object;", ordinal = 3, slice = "mud")
    }, slice = @Slice(id = "mud", from = @At(value = "CONSTANT", args = "stringValue=abundant_atmosphere:mud_door")))
    private static Object spicedcider$mudOpens(Object original) {
        return SoundEvents.PACKED_MUD_BREAK;
    }
}

package com.evandev.spicedcider.mixin.platform;

import com.blackgear.platform.core.util.event.Event;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

@IfModLoaded("platform")
@Mixin(value = Event.class, remap = false)
public abstract class EventInvokeFastMixin {
    @Inject(method = "invokeFast", at = @At("HEAD"), cancellable = true)
    private static void spicedcider$invokeReflectively(Object callback, Method method, Object[] args, CallbackInfoReturnable<Object> cir) throws Throwable {
        try {
            cir.setReturnValue(method.invoke(callback, args));
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }
}

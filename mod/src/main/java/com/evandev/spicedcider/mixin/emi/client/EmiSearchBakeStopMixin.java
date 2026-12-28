package com.evandev.spicedcider.mixin.emi.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import dev.emi.emi.search.EmiSearch;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Iterator;

@IfModLoaded("emi")
@Mixin(value = EmiSearch.class, remap = false)
public class EmiSearchBakeStopMixin {
    @WrapOperation(method = "bake", at = @At(value = "INVOKE", target = "Ljava/util/Iterator;hasNext()Z", ordinal = 0))
    private static boolean spicedcider$stopWithoutLevel(Iterator<?> stacks, Operation<Boolean> original) {
        return Minecraft.getInstance().level != null && original.call(stacks);
    }
}

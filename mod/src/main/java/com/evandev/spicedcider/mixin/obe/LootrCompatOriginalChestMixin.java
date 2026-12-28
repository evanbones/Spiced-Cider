package com.evandev.spicedcider.mixin.obe;

import com.evandev.spicedcider.compat.lootr.LootrOriginalChest;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import fr.madu59.obe.client.compat.lootr.LootrCompat;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@IfModLoaded("obe")
@IfModLoaded("lootr")
@Mixin(value = LootrCompat.class, remap = false)
public abstract class LootrCompatOriginalChestMixin {
    @Inject(method = "getChestCacheKey", at = @At("RETURN"), cancellable = true)
    private static void spicedcider$originalCacheKey(BlockEntity entity, CallbackInfoReturnable<Object> cir) {
        Block original = LootrOriginalChest.of(entity);
        if (original != null) cir.setReturnValue(List.of(original, cir.getReturnValue()));
    }
}

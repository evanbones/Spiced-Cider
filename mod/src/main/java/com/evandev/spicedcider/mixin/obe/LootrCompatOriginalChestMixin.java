package com.evandev.spicedcider.mixin.obe;

import com.evandev.spicedcider.compat.lootr.LootrOriginalChest;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import fr.madu59.obe.client.compat.lootr.LootrCompat;
import fr.madu59.obe.client.registry.MaterialGetter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@IfModLoaded("obe")
@IfModLoaded("lootr")
@Mixin(value = LootrCompat.class, remap = false)
public abstract class LootrCompatOriginalChestMixin {
    @Inject(method = "getChestMaterial(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/entity/BlockEntity;)Lnet/minecraft/resources/ResourceLocation;", at = @At("HEAD"), cancellable = true)
    private static void spicedcider$originalMaterial(BlockState state, BlockEntity entity, CallbackInfoReturnable<ResourceLocation> cir) {
        Block original = LootrOriginalChest.of(entity);
        if (original == null) return;
        ResourceLocation material = MaterialGetter.getMaterial(original.defaultBlockState());
        if (material != null) cir.setReturnValue(material);
    }

    @Inject(method = "getChestCacheKey", at = @At("RETURN"), cancellable = true)
    private static void spicedcider$originalCacheKey(BlockEntity entity, CallbackInfoReturnable<Object> cir) {
        Block original = LootrOriginalChest.of(entity);
        if (original != null) cir.setReturnValue(List.of(original, cir.getReturnValue()));
    }
}

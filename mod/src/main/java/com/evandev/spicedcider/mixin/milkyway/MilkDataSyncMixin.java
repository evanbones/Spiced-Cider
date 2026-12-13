package com.evandev.spicedcider.mixin.milkyway;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.serialization.Codec;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("milky_way")
@Mixin(targets = "com.davigj.milky_way.core.other.MWDataMapUtil", remap = false)
public class MilkDataSyncMixin {

    @WrapOperation(method = "<clinit>", at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/registries/datamaps/DataMapType;builder(Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/resources/ResourceKey;Lcom/mojang/serialization/Codec;)Lnet/neoforged/neoforge/registries/datamaps/DataMapType$Builder;"))
    private static <T, R> DataMapType.Builder<T, R> spicedcider$syncMilkData(ResourceLocation id, ResourceKey<Registry<R>> registry, Codec<T> codec, Operation<DataMapType.Builder<T, R>> original) {
        return original.call(id, registry, codec).synced(codec, false);
    }
}

package com.evandev.spicedcider.mixin.modestmagic;

import com.evandev.spicedcider.compat.slimetime.SummonedSlimeColor;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("modestmagic")
@IfModLoaded("slime_time")
@IfModLoaded("emi")
@Mixin(targets = "com.baisylia.modestmagic.integration.emi.SummoningEmiRecipe", remap = false)
public class SummoningEmiSlimeColorMixin {

    @WrapOperation(method = "initEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;load(Lnet/minecraft/nbt/CompoundTag;)V", remap = true))
    private void spicedcider$colorSlime(Entity entity, CompoundTag tag, Operation<Void> original) {
        original.call(entity, tag);
        SummonedSlimeColor.apply(entity);
    }
}

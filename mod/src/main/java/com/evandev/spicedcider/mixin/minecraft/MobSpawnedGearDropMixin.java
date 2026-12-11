package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Mob.class)
public class MobSpawnedGearDropMixin {

    @ModifyExpressionValue(method = "dropCustomDeathLoot", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;getEquipmentDropChance(Lnet/minecraft/world/entity/EquipmentSlot;)F"))
    private float spicedcider$keepSpawnedGear(float chance) {
        return chance <= 1.0F && SpicedCiderConfig.feature("mobsKeepSpawnedGear") ? 0.0F : chance;
    }
}

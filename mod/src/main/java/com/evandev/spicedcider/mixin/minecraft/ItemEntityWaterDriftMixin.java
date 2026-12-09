package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.content.water.WaterItemDrift;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ItemEntity.class)
public abstract class ItemEntityWaterDriftMixin {
    @ModifyArg(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/item/ItemEntity;move(Lnet/minecraft/world/entity/MoverType;Lnet/minecraft/world/phys/Vec3;)V"), index = 1)
    private Vec3 spicedcider$waterDrift(Vec3 motion) {
        return WaterItemDrift.apply((ItemEntity) (Object) this, motion);
    }
}

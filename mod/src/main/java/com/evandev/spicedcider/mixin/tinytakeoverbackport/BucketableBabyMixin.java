package com.evandev.spicedcider.mixin.tinytakeoverbackport;

import com.evandev.tiny_takeover_backport.entity.ModifiableBaby;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("tiny_takeover_backport")
@Mixin(Bucketable.class)
public interface BucketableBabyMixin {
    @Inject(method = "saveDefaultDataToBucketTag", at = @At("TAIL"))
    private static void spicedcider$saveBaby(Mob mob, ItemStack bucket, CallbackInfo ci) {
        if (mob instanceof ModifiableBaby) {
            CustomData.update(DataComponents.BUCKET_ENTITY_DATA, bucket, tag -> tag.putBoolean("IsBaby", mob.isBaby()));
        }
    }

    @Inject(method = "loadDefaultDataFromBucketTag", at = @At("TAIL"))
    private static void spicedcider$loadBaby(Mob mob, CompoundTag tag, CallbackInfo ci) {
        if (mob instanceof ModifiableBaby baby && tag.contains("IsBaby")) {
            baby.tiny_takeover_backport$setBaby(tag.getBoolean("IsBaby"));
        }
    }
}

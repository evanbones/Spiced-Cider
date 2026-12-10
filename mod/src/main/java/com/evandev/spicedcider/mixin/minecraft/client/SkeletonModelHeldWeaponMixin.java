package com.evandev.spicedcider.mixin.minecraft.client;

import com.evandev.spicedcider.content.item.musket.MusketItem;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.SkeletonModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkeletonModel.class)
public abstract class SkeletonModelHeldWeaponMixin<T extends Mob> extends HumanoidModel<T> {
    @Unique
    private static final TagKey<Item> spicedcider$KNIVES = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "tools/knife"));

    public SkeletonModelHeldWeaponMixin(ModelPart root) {
        super(root);
    }

    @Inject(method = "prepareMobModel", at = @At("TAIL"))
    private void spicedcider$weaponPose(T entity, float limbSwing, float limbSwingAmount, float partialTick, CallbackInfo ci) {
        ItemStack stack = entity.getMainHandItem();
        ArmPose pose;
        if (stack.getItem() instanceof MusketItem) {
            pose = entity.isUsingItem() ? ArmPose.CROSSBOW_CHARGE
                    : entity.isAggressive() && MusketItem.isLoaded(stack) ? ArmPose.CROSSBOW_HOLD : ArmPose.ITEM;
        } else if (spicedcider$heldLow(stack)) {
            pose = ArmPose.ITEM;
        } else {
            return;
        }
        if (entity.getMainArm() == HumanoidArm.RIGHT) this.rightArmPose = pose;
        else this.leftArmPose = pose;
    }

    @WrapOperation(method = "setupAnim", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;isAggressive()Z"))
    private boolean spicedcider$keepWeaponPose(Mob mob, Operation<Boolean> original) {
        ItemStack stack = mob.getMainHandItem();
        if (spicedcider$heldLow(stack) || stack.getItem() instanceof MusketItem) return false;
        return original.call(mob);
    }

    @Unique
    private static boolean spicedcider$heldLow(ItemStack stack) {
        return stack.is(spicedcider$KNIVES) || stack.is(ItemTags.AXES);
    }
}

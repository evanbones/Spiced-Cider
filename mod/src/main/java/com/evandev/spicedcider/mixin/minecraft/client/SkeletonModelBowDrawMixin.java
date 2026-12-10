package com.evandev.spicedcider.mixin.minecraft.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.SkeletonModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkeletonModel.class)
public abstract class SkeletonModelBowDrawMixin<T extends Mob> extends HumanoidModel<T> {
    private static final float DRAW_TICKS = 20.0F;

    public SkeletonModelBowDrawMixin(ModelPart root) {
        super(root);
    }

    @WrapOperation(method = {"prepareMobModel", "setupAnim"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"))
    private boolean spicedcider$anyBow(ItemStack stack, Item item, Operation<Boolean> original) {
        return original.call(stack, item) || stack.getItem() instanceof BowItem;
    }

    @Inject(method = "setupAnim", at = @At("TAIL"))
    private void spicedcider$drawString(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        boolean rightBow = this.rightArmPose == ArmPose.BOW_AND_ARROW;
        if (!rightBow && this.leftArmPose != ArmPose.BOW_AND_ARROW) return;
        float pull = entity.isUsingItem() ? Mth.clamp((entity.getTicksUsingItem() + Mth.frac(ageInTicks)) / DRAW_TICKS, 0.0F, 1.0F) : 0.0F;
        float slack = (1.0F - pull) * (1.0F - pull);
        float side = rightBow ? 1.0F : -1.0F;
        ModelPart drawArm = rightBow ? this.leftArm : this.rightArm;
        drawArm.yRot += side * 0.4F * slack;
        drawArm.z -= 3.5F * slack;
        drawArm.x -= side * 1.0F * slack;
    }
}

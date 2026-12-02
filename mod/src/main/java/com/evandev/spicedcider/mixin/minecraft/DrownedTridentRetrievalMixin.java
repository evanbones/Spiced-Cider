package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.goals.RetrieveTridentGoal;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Drowned.class)
public abstract class DrownedTridentRetrievalMixin extends Zombie {

    protected DrownedTridentRetrievalMixin(EntityType<? extends Zombie> type, Level level) {
        super(type, level);
    }

    @Inject(method = "addBehaviourGoals", at = @At("TAIL"))
    private void spicedcider$addRetrieveGoal(CallbackInfo ci) {
        this.goalSelector.addGoal(1, new RetrieveTridentGoal(this, 1.0));
    }

    @Inject(method = "performRangedAttack", at = @At("HEAD"), cancellable = true)
    private void spicedcider$needsTrident(LivingEntity target, float distanceFactor, CallbackInfo ci) {
        if (RetrieveTridentGoal.enabled() && !this.getMainHandItem().is(Items.TRIDENT)) ci.cancel();
    }

    @ModifyArg(method = "performRangedAttack", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/projectile/ThrownTrident;<init>(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;)V"), index = 2)
    private ItemStack spicedcider$throwHeldTrident(ItemStack stack) {
        return RetrieveTridentGoal.enabled() ? this.getMainHandItem().copy() : stack;
    }

    @Inject(method = "performRangedAttack", at = @At("TAIL"))
    private void spicedcider$emptyHand(LivingEntity target, float distanceFactor, CallbackInfo ci) {
        if (RetrieveTridentGoal.enabled()) {
            this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            this.stopUsingItem();
        }
    }
}

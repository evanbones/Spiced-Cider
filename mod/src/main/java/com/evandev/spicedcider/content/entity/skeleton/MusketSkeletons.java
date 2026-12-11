package com.evandev.spicedcider.content.entity.skeleton;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.content.item.musket.MusketBallEntity;
import com.evandev.spicedcider.registry.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class MusketSkeletons {
    private static final float CHANCE = 0.01F;
    private static final ResourceLocation FORGOTTEN = ResourceLocation.fromNamespaceAndPath("quark", "forgotten");
    private static final int FORGOTTEN_BLINDNESS_TICKS = 100;

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof AbstractSkeleton skeleton)) return;
        skeleton.goalSelector.addGoal(3, new MusketAttackGoal(skeleton));
        if (event.loadedFromDisk() || !SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.musketSkeletons, false)) return;
        if (!(skeleton.getMainHandItem().getItem() instanceof BowItem) || skeleton.getRandom().nextFloat() >= CHANCE) return;
        skeleton.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.MUSKET.get()));
        skeleton.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }

    @SubscribeEvent
    public static void onDamage(LivingDamageEvent.Post event) {
        DamageSource source = event.getSource();
        Entity shooter = source.getEntity();
        if (shooter == null || !(source.getDirectEntity() instanceof MusketBallEntity)
                || !FORGOTTEN.equals(BuiltInRegistries.ENTITY_TYPE.getKey(shooter.getType()))) return;
        event.getEntity().addEffect(new MobEffectInstance(MobEffects.BLINDNESS, FORGOTTEN_BLINDNESS_TICKS, 0), shooter);
    }
}

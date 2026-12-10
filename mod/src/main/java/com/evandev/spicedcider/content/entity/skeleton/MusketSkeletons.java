package com.evandev.spicedcider.content.entity.skeleton;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.registry.ModItems;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class MusketSkeletons {
    private static final float CHANCE = 0.01F;

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof AbstractSkeleton skeleton)) return;
        skeleton.goalSelector.addGoal(3, new MusketAttackGoal(skeleton));
        if (event.loadedFromDisk() || !SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.musketSkeletons, false)) return;
        if (!(skeleton.getMainHandItem().getItem() instanceof BowItem) || skeleton.getRandom().nextFloat() >= CHANCE) return;
        skeleton.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.MUSKET.get()));
        skeleton.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }
}

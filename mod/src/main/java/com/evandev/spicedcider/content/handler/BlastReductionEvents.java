package com.evandev.spicedcider.content.handler;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.registry.ModAttributes;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class BlastReductionEvents {

    @SubscribeEvent
    public static void onLivingDamage(LivingDamageEvent.Pre event) {
        if (!event.getSource().is(DamageTypeTags.IS_EXPLOSION)) return;
        LivingEntity target = event.getEntity();
        double[] reduction = {0.0};
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            target.getItemBySlot(slot).forEachModifier(slot, (attribute, modifier) -> {
                if (attribute.is(ModAttributes.EXPLOSIVE_DAMAGE_REDUCTION.getKey())) reduction[0] += modifier.amount();
            });
        }
        if (reduction[0] > 0.0) event.setNewDamage(event.getNewDamage() * (float) Math.max(0.0, 1.0 - reduction[0]));
    }
}

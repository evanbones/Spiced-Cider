package com.evandev.spicedcider.content.handler;

import com.evandev.spicedcider.SpicedCider;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class TurtleHelmetAirClamp {
    @SubscribeEvent
    public static void clampAir(LivingEquipmentChangeEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.getAirSupply() > entity.getMaxAirSupply()) entity.setAirSupply(entity.getMaxAirSupply());
    }
}

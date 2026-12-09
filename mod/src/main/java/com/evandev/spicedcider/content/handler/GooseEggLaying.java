package com.evandev.spicedcider.content.handler;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.compat.nomansland.Geese;
import com.evandev.spicedcider.registry.ModAttachments;
import com.evandev.spicedcider.registry.ModItems;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class GooseEggLaying {
    @SubscribeEvent
    public static void onTick(EntityTickEvent.Post event) {
        Entity entity = event.getEntity();
        if (ModItems.GOOSE_EGG == null || entity.level().isClientSide || !Geese.is(entity)) return;
        if (!(entity instanceof LivingEntity goose) || !goose.isAlive() || goose.isBaby()) return;
        int time = goose.getData(ModAttachments.GOOSE_EGG_TIME);
        if (time <= 0) {
            if (time == 0) {
                goose.playSound(SoundEvents.CHICKEN_EGG, 1.0F, (goose.getRandom().nextFloat() - goose.getRandom().nextFloat()) * 0.2F + 1.0F);
                goose.spawnAtLocation(ModItems.GOOSE_EGG.get());
                goose.gameEvent(GameEvent.ENTITY_PLACE);
            }
            time = goose.getRandom().nextInt(6000) + 6000;
        }
        goose.setData(ModAttachments.GOOSE_EGG_TIME, time - 1);
    }
}

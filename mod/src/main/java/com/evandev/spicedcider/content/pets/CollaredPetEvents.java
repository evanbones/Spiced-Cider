package com.evandev.spicedcider.content.pets;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.compat.redomesticate.CollarTags;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.util.UUID;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class CollaredPetEvents {
    private static final boolean REDOMESTICATE = ModList.get().isLoaded("redomesticate");

    @SubscribeEvent
    public static void onTick(EntityTickEvent.Post event) {
        if (!REDOMESTICATE || !(event.getEntity() instanceof LivingEntity entity) || !entity.isAlive()) return;
        if ((entity.tickCount + entity.getId()) % 20 != 0 || !(entity.level() instanceof ServerLevel level)) return;
        CollaredPets pets = CollaredPets.get(level.getServer());
        UUID owner = CollarTags.collaredOwner(entity);
        if (owner == null) {
            if (pets.tracks(entity.getUUID())) pets.remove(entity.getUUID());
            return;
        }
        pets.update(owner, entity.getUUID(), GlobalPos.of(level.dimension(), entity.blockPosition()));
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (REDOMESTICATE && event.getEntity().level() instanceof ServerLevel level) {
            CollaredPets.get(level.getServer()).remove(event.getEntity().getUUID());
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (REDOMESTICATE && event.getEntity() instanceof ServerPlayer player) {
            CollaredPets.get(player.server).sync(player);
        }
    }
}

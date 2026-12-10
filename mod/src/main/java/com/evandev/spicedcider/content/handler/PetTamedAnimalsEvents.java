package com.evandev.spicedcider.content.handler;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.registry.ModTags;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.lang.reflect.Method;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class PetTamedAnimalsEvents {
    @SubscribeEvent
    public static void onInteract(PlayerInteractEvent.EntityInteract event) {
        if (!SpicedCiderConfig.COMMON.petTamedAnimals.get()) return;
        Player player = event.getEntity();
        if (event.getHand() != InteractionHand.MAIN_HAND || !player.isSecondaryUseActive() || !player.getMainHandItem().isEmpty()) return;
        if (!(event.getTarget() instanceof TamableAnimal pet) || !pet.isTame() || !pet.isOwnedBy(player)) return;
        if (pet.getType().is(ModTags.EntityTypes.NOT_PETTABLE) || hasBackpack(pet)) return;

        if (!event.getLevel().isClientSide) {
            event.getLevel().broadcastEntityEvent(pet, EntityEvent.TAMING_SUCCEEDED);
            pet.playAmbientSound();
        }
        player.swing(InteractionHand.MAIN_HAND);
        event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide));
        event.setCanceled(true);
    }

    private static boolean hasBackpack(TamableAnimal pet) {
        try {
            Method method = pet.getClass().getMethod("hasBackpack");
            return (boolean) method.invoke(pet);
        } catch (ReflectiveOperationException e) {
            return false;
        }
    }
}

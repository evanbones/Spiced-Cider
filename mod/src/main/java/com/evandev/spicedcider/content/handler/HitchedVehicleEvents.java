package com.evandev.spicedcider.content.handler;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.compat.boatload.BoatChests;
import com.evandev.spicedcider.compat.boatload.VehicleCushions;
import com.evandev.spicedcider.compat.carryon.CarryOnCompat;
import com.evandev.spicedcider.entities.vehicle.HitchedVehicle;
import com.evandev.spicedcider.entities.vehicle.VehicleHitch;
import com.evandev.spicedcider.entities.vehicle.VehicleKind;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class HitchedVehicleEvents {

    @SubscribeEvent
    public static void onHorseTicked(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof AbstractHorse horse)) return;
        HitchedVehicle vehicle = VehicleHitch.vehicleOf(horse);
        if (vehicle != null) vehicle.onPullerTicked(horse);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onVehicleInteract(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        if (event.getTarget() instanceof HitchedVehicle vehicle) {
            if (vehicle.kind == VehicleKind.PLOW && VehicleCushions.isCushion(event.getItemStack())) finish(event, InteractionResult.PASS);
            return;
        }
        if (!(event.getTarget() instanceof VehicleEntity boat) || !BoatChests.canCarryChests(boat)) return;
        if (CarryOnCompat.isCarryingBlock(player)) {
            if (player instanceof ServerPlayer server && event.getHand() == InteractionHand.MAIN_HAND) CarryOnCompat.placeInBoat(server, boat);
            finish(event, InteractionResult.sidedSuccess(event.getLevel().isClientSide));
            return;
        }
        if (player instanceof ServerPlayer server && player.isSecondaryUseActive() && event.getHand() == InteractionHand.MAIN_HAND
                && BoatChests.isAimedAt(boat, player) && CarryOnCompat.takeFromBoat(server, boat)) {
            finish(event, InteractionResult.CONSUME);
        }
    }

    private static void finish(PlayerInteractEvent.EntityInteract event, InteractionResult result) {
        event.setCancellationResult(result);
        event.setCanceled(true);
    }
}

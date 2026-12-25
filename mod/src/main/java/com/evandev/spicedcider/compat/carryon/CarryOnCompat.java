package com.evandev.spicedcider.compat.carryon;

import com.evandev.spicedcider.entities.vehicle.HitchedVehicle;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.phys.HitResult;
import net.neoforged.fml.ModList;

public class CarryOnCompat {
    private static final boolean LOADED = ModList.get().isLoaded("carryon");

    public static boolean isLoaded() {
        return LOADED;
    }

    public static boolean isCarrying(Player player) {
        return LOADED && CarryOnBridge.isCarrying(player);
    }

    public static boolean isCarryingBlock(Player player) {
        return LOADED && CarryOnBridge.isCarryingBlock(player);
    }

    public static boolean canPickUp(Player player, HitResult aim) {
        return LOADED && CarryOnBridge.canPickUp(player, aim);
    }

    public static void placeInVehicle(ServerPlayer player, HitchedVehicle vehicle) {
        if (LOADED) CarryOnBridge.placeInVehicle(player, vehicle);
    }

    public static boolean takeFromVehicle(ServerPlayer player, HitchedVehicle vehicle, int slot) {
        return LOADED && CarryOnBridge.takeFromVehicle(player, vehicle, slot);
    }

    public static boolean handsAreFull(Player player) {
        return LOADED && CarryOnBridge.handsAreFull(player);
    }

    public static void placeInBoat(ServerPlayer player, VehicleEntity boat) {
        if (LOADED) CarryOnBridge.placeInBoat(player, boat);
    }

    public static boolean takeFromBoat(ServerPlayer player, VehicleEntity boat) {
        return LOADED && CarryOnBridge.takeFromBoat(player, boat);
    }
}

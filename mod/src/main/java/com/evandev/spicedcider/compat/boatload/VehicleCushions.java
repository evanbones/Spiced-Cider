package com.evandev.spicedcider.compat.boatload;

import com.evandev.spicedcider.entities.vehicle.HitchedVehicle;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

public class VehicleCushions {
    private static final boolean LOADED = ModList.get().isLoaded("boatload");

    public static boolean isLoaded() {
        return LOADED;
    }

    public static boolean isCushion(ItemStack stack) {
        return LOADED && BoatloadBridge.isCushion(stack);
    }

    public static boolean keepsOut(HitchedVehicle vehicle, Entity passenger) {
        return LOADED && BoatloadBridge.cushionKeepsOut(vehicle, passenger);
    }

    public static void fromItem(ItemStack stack, HitchedVehicle vehicle) {
        if (LOADED) BoatloadBridge.cushionFromItem(stack, vehicle);
    }

    public static void toItem(HitchedVehicle vehicle, ItemStack stack) {
        if (LOADED) BoatloadBridge.cushionToItem(vehicle, stack);
    }

    public static void dropSeparately(HitchedVehicle vehicle) {
        if (LOADED) BoatloadBridge.dropCushion(vehicle);
    }
}

package com.evandev.spicedcider.compat.boatload;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class BoatChests {
    private static final AABB BOAT_CHEST = new AABB(-0.45, 0.1, -0.95, 0.45, 1.05, 0.0);

    public static boolean canCarryChests(VehicleEntity vehicle) {
        return VehicleCushions.isLoaded() && (vehicle instanceof Boat || vehicle instanceof AbstractMinecart);
    }

    public static ItemStack chest(VehicleEntity vehicle) {
        return canCarryChests(vehicle) ? BoatloadBridge.chest(vehicle) : ItemStack.EMPTY;
    }

    public static boolean load(VehicleEntity vehicle, Player player, ItemStack chest, BlockEntity blockEntity) {
        return canCarryChests(vehicle) && BoatloadBridge.load(vehicle, player, chest, blockEntity);
    }

    public static void unload(VehicleEntity vehicle) {
        BoatloadBridge.unload(vehicle);
    }

    public static boolean isAimedAt(VehicleEntity vehicle, Player player) {
        if (!(vehicle instanceof Boat)) return true;
        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getViewVector(1.0F).scale(player.entityInteractionRange() + 2.0));
        float yaw = vehicle.getYRot() * Mth.DEG_TO_RAD;
        return BOAT_CHEST.clip(eye.subtract(vehicle.position()).yRot(yaw), end.subtract(vehicle.position()).yRot(yaw)).isPresent();
    }
}

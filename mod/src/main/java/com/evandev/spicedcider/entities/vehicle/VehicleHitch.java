package com.evandev.spicedcider.entities.vehicle;

import com.evandev.spicedcider.registry.ModAttachments;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

public class VehicleHitch {
    @Nullable
    private HitchedVehicle vehicle;

    @Nullable
    public static HitchedVehicle vehicleOf(Entity puller) {
        VehicleHitch hitch = puller.getExistingData(ModAttachments.VEHICLE_HITCH).orElse(null);
        if (hitch == null || hitch.vehicle == null) return null;
        if (hitch.vehicle.isRemoved() || hitch.vehicle.level() != puller.level()) {
            hitch.vehicle = null;
        }
        return hitch.vehicle;
    }

    public static void set(Entity puller, @Nullable HitchedVehicle vehicle) {
        puller.getData(ModAttachments.VEHICLE_HITCH).vehicle = vehicle;
    }
}

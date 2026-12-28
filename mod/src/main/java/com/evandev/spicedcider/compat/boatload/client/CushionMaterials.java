package com.evandev.spicedcider.compat.boatload.client;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.entities.vehicle.HitchedVehicle;
import com.evandev.spicedcider.entities.vehicle.VehicleKind;
import com.teamabnormals.boatload.core.other.BoatloadDataMaps;
import com.teamabnormals.boatload.core.other.BoatloadMaterials;
import com.teamabnormals.boatload.core.other.util.BoatloadCushionUtil;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

class CushionMaterials {
    private static final Map<String, Material> MATERIALS = new HashMap<>();

    @Nullable
    static Material of(HitchedVehicle vehicle) {
        String color = color(vehicle);
        return color == null ? null : MATERIALS.computeIfAbsent((vehicle.kind == VehicleKind.WAGON ? "wagon_" : "cart_") + color, name -> new Material(BoatloadMaterials.VEHICLE_CUSHION_SHEET,
                ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "entity/vehicle_cushion/" + name)));
    }

    @Nullable
    static Material ofMinecart(Entity minecart) {
        String color = color(minecart);
        return color == null ? null : BoatloadMaterials.getCushionMaterial("minecart", color);
    }

    @Nullable
    private static String color(Entity vehicle) {
        return BoatloadCushionUtil.getVehicleCushion(vehicle).map(BoatloadDataMaps.VehicleCushion::name).orElse(null);
    }
}

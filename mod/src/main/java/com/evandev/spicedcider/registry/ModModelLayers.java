package com.evandev.spicedcider.registry;

import com.evandev.spicedcider.entities.vehicle.VehicleKind;
import com.evandev.spicedcider.SpicedCider;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;

public class ModModelLayers {
    public static ModelLayerLocation vehicle(VehicleKind kind) {
        return new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, kind.id), "main");
    }

    public static final ModelLayerLocation COBWEB_PROJECTILE = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "cobweb_projectile"), "main"
    );
    public static final ModelLayerLocation BALLOON = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "balloon"), "main"
    );
    public static final ModelLayerLocation SPUTTER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "sputter"), "main"
    );
    public static final ModelLayerLocation SPUTTER_ARROWFUL = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "sputter"), "arrowful"
    );
    public static final ModelLayerLocation STRAW_GOLEM = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "straw_golem"), "main"
    );
    public static final ModelLayerLocation PATHFINDER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "pathfinder"), "main"
    );
    public static final ModelLayerLocation WRAITH = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "wraith"), "main"
    );
    public static final ModelLayerLocation WILDFIRE = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "wildfire"), "main"
    );
}

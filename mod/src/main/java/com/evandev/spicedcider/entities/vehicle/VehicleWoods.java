package com.evandev.spicedcider.entities.vehicle;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.content.item.VehicleItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;

import java.util.List;

public class VehicleWoods {
    public static final List<String> VANILLA = List.of("oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry", "bamboo", "crimson", "warped");
    private static final String PLANKS_SUFFIX = " Planks";

    public static List<VehicleItem> items(VehicleKind kind) {
        return BuiltInRegistries.ITEM.stream()
                .filter(item -> item instanceof VehicleItem vehicle && vehicle.kind == kind)
                .map(VehicleItem.class::cast).toList();
    }

    public static Component name(VehicleItem vehicle) {
        String name = BuiltInRegistries.ITEM.get(vehicle.planks).getDescription().getString();
        if (name.endsWith(PLANKS_SUFFIX)) name = name.substring(0, name.length() - PLANKS_SUFFIX.length());
        return Component.translatable("item_type." + SpicedCider.MOD_ID + "." + vehicle.kind.id, name);
    }
}

package com.evandev.spicedcider.compat.emi;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.content.item.VehicleItem;
import com.evandev.spicedcider.entities.vehicle.VehicleKind;
import com.evandev.spicedcider.entities.vehicle.VehicleWoods;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiInfoRecipe;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public class VehicleEmiRecipes {

    public static void register(EmiRegistry registry) {
        for (VehicleKind kind : VehicleKind.values()) {
            String key = "lore." + SpicedCider.MOD_ID + "." + kind.id;
            if (!I18n.exists(key)) continue;
            for (VehicleItem vehicle : VehicleWoods.items(kind)) {
                ResourceLocation id = BuiltInRegistries.ITEM.getKey(vehicle);
                registry.addRecipe(new EmiInfoRecipe(List.of(EmiStack.of(vehicle)), List.of(Component.translatable(key)),
                        ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "/vehicle_info/" + id.getNamespace() + "/" + id.getPath())));
            }
        }
    }
}

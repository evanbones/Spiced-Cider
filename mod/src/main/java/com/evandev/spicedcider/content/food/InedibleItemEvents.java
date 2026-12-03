package com.evandev.spicedcider.content.food;

import com.evandev.spicedcider.SpicedCider;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

import java.util.List;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class InedibleItemEvents {

    private static final List<ResourceLocation> ITEMS = List.of(
            ResourceLocation.fromNamespaceAndPath("nomansland", "awkward_residue"));

    @SubscribeEvent
    public static void removeFood(ModifyDefaultComponentsEvent event) {
        for (ResourceLocation id : ITEMS) {
            BuiltInRegistries.ITEM.getOptional(id).ifPresent(item -> event.modify(item, builder -> builder.remove(DataComponents.FOOD)));
        }
    }
}

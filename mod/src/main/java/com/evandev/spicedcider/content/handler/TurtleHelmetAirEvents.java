package com.evandev.spicedcider.content.handler;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.registry.ModAttributes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;

import net.minecraft.resources.ResourceLocation;

@EventBusSubscriber(modid = SpicedCider.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public class TurtleHelmetAirEvents {
    public static final int TICKS_PER_BUBBLE = 30;
    public static final double DEFAULT_BUBBLES = 10.0;
    private static final ResourceLocation TURTLE_AIR = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "turtle_air");

    @SubscribeEvent
    public static void addMaxAir(EntityAttributeModificationEvent event) {
        event.getTypes().forEach(type -> {
            if (!event.has(type, ModAttributes.MAX_AIR)) event.add(type, ModAttributes.MAX_AIR);
        });
    }

    @SubscribeEvent
    public static void turtleShellAir(ModifyDefaultComponentsEvent event) {
        if (!SpicedCiderConfig.STARTUP.turtleHelmetAir.get()) return;
        event.modify(Items.TURTLE_HELMET, builder -> {
            ItemAttributeModifiers modifiers = Items.TURTLE_HELMET.components().getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
            builder.set(DataComponents.ATTRIBUTE_MODIFIERS, modifiers.withModifierAdded(ModAttributes.MAX_AIR,
                    new AttributeModifier(TURTLE_AIR, 30.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.HEAD));
        });
    }
}

package com.evandev.spicedcider.content.handler;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class FlatArmorEvents {

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void removeToughness(ModifyDefaultComponentsEvent event) {
        if (!SpicedCiderConfig.STARTUP.flatArmor.get()) return;
        for (Item item : event.getAllItems().toList()) {
            ItemAttributeModifiers base = item.components().getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
            if (base.modifiers().isEmpty()) base = item.getDefaultAttributeModifiers();
            if (base.modifiers().stream().noneMatch(entry -> entry.attribute().is(Attributes.ARMOR_TOUGHNESS))) continue;

            ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();
            for (ItemAttributeModifiers.Entry entry : base.modifiers()) {
                if (!entry.attribute().is(Attributes.ARMOR_TOUGHNESS)) builder.add(entry.attribute(), entry.modifier(), entry.slot());
            }
            ItemAttributeModifiers stripped = builder.build().withTooltip(base.showInTooltip());
            event.modify(item, patch -> patch.set(DataComponents.ATTRIBUTE_MODIFIERS, stripped));
        }
    }
}

package com.evandev.spicedcider.client.events;

import com.evandev.spicedcider.SpicedCider;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.List;
import java.util.Set;

@EventBusSubscriber(modid = SpicedCider.MOD_ID, value = Dist.CLIENT)
public class TooltipCleanupEvents {

    private static final Set<String> HIDDEN_KEYS = Set.of(
            "quark.misc.repaired",
            "tooltip.bountifulfares.dyeable",
            "item.chalk.chalk.tooltip.dyeable",
            "tooltip.farmersdelight.placeable",
            "tooltip.farmersdelight.placeable_sneaking",
            "item.glass_wind_bell.customizable"
    );

    private static final Set<String> INDENTED_HEADER_KEYS = Set.of(
            "text.tide.accessory_tooltip.prefix",
            "tooltip.bountifulfares.when_eaten",
            "tooltip.bountifulfares.when_animals_nearby"
    );

    private static final String CLEANSES_KEY = "tooltip.bountifulfares.removes";
    private static final String WHEN_DRUNK_KEY = "tooltip.bountifulfares.when_drunk";
    private static final String CLEANSES_ALL_KEY = "tooltip.bountifulfares.removes_all_effects";

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onItemTooltip(ItemTooltipEvent event) {
        List<Component> tooltip = event.getToolTip();
        dropCleansesAll(tooltip);
        ItemStack stack = event.getItemStack();
        if (tooltip.size() > 1 && stack.has(DataComponents.FOOD)
                && stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY).modifiers().isEmpty()) {
            tooltip.subList(1, tooltip.size()).removeIf(TooltipCleanupEvents::isAttributeLine);
        }
        if (tooltip.size() > 1) {
            tooltip.subList(1, tooltip.size()).removeIf(TooltipCleanupEvents::isHidden);
        }
        indentAfterHeaders(tooltip);
    }

    private static void indentAfterHeaders(List<Component> tooltip) {
        for (int i = 1; i < tooltip.size() - 1; i++) {
            if (!(tooltip.get(i).getContents() instanceof TranslatableContents contents)) continue;
            if (INDENTED_HEADER_KEYS.contains(contents.getKey())) {
                indent(tooltip, i + 1);
            } else if (CLEANSES_KEY.equals(contents.getKey())) {
                for (int j = i + 1; j < tooltip.size() && isEffectName(tooltip.get(j)); j++) indent(tooltip, j);
            }
        }
    }

    private static void indent(List<Component> tooltip, int index) {
        Component line = tooltip.get(index);
        if (!line.getString().startsWith(" ")) tooltip.set(index, Component.literal(" ").withStyle(line.getStyle()).append(line));
    }

    private static boolean isEffectName(Component line) {
        return line.getContents() instanceof TranslatableContents contents && contents.getKey().startsWith("effect.");
    }

    private static void dropCleansesAll(List<Component> tooltip) {
        for (int i = 1; i < tooltip.size() - 1; i++) {
            if (!hasKey(tooltip.get(i), WHEN_DRUNK_KEY) || !hasKey(tooltip.get(i + 1), CLEANSES_ALL_KEY)) continue;
            int from = i > 1 && isBlank(tooltip.get(i - 1)) ? i - 1 : i;
            tooltip.subList(from, i + 2).clear();
            return;
        }
    }

    private static boolean isAttributeLine(Component line) {
        return line.getContents() instanceof TranslatableContents contents
                && (contents.getKey().startsWith("neoforge.modifier.") || contents.getKey().startsWith("attribute.modifier."));
    }

    private static boolean hasKey(Component line, String key) {
        return line.getContents() instanceof TranslatableContents contents && key.equals(contents.getKey());
    }

    private static boolean isBlank(Component line) {
        return line instanceof MutableComponent && line.getSiblings().isEmpty()
                && line.getContents() instanceof PlainTextContents text && text.text().isEmpty();
    }

    private static boolean isHidden(Component component) {
        if (component.getContents() instanceof TranslatableContents contents && HIDDEN_KEYS.contains(contents.getKey())) {
            return true;
        }
        for (Component sibling : component.getSiblings()) {
            if (isHidden(sibling)) return true;
        }
        return false;
    }
}

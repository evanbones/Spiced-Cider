package com.evandev.spicedcider.client.tooltip;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.compat.reliableremover.ReliableRemoverCompat;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.content.handler.GrindstoneSharpeningEvents;
import com.mojang.datafixers.util.Either;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

@EventBusSubscriber(modid = SpicedCider.MOD_ID, value = Dist.CLIENT)
public class RepairTooltips {
    private static final int MAX_GROUPS = 6;
    private static final Map<Item, List<List<ItemStack>>> CACHE = new HashMap<>();

    @SubscribeEvent
    public static void onGatherComponents(RenderTooltipEvent.GatherComponents event) {
        ItemStack stack = event.getItemStack();
        if (!Screen.hasShiftDown() || !stack.isDamageableItem()
                || !SpicedCiderConfig.clientOr(SpicedCiderConfig.CLIENT.repairMaterialTooltip, false)) return;
        List<List<ItemStack>> materials = CACHE.computeIfAbsent(stack.getItem(), item -> find(stack));
        boolean sharpenable = SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.grindstoneSharpening, false) && GrindstoneSharpeningEvents.canSharpen(stack);
        if (materials.isEmpty() && !sharpenable) return;
        List<Either<FormattedText, TooltipComponent>> elements = event.getTooltipElements();
        elements.add(Math.min(1, elements.size()), Either.right(new RepairTooltip(materials, sharpenable)));
    }

    @SubscribeEvent
    public static void onTagsUpdated(TagsUpdatedEvent event) {
        CACHE.clear();
    }

    private static List<List<ItemStack>> find(ItemStack stack) {
        Item item = stack.getItem();
        List<Ingredient> ingredients = new ArrayList<>();
        if (item instanceof TieredItem tiered) addSafely(ingredients, () -> tiered.getTier().getRepairIngredient());
        if (item instanceof ArmorItem armor) addSafely(ingredients, () -> armor.getMaterial().value().repairIngredient().get());
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
        TagKey<Item> tag = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "repair_materials/" + id.getNamespace() + "/" + id.getPath()));
        ingredients.add(Ingredient.of(tag));

        List<List<ItemStack>> groups = new ArrayList<>();
        Set<Item> seen = new LinkedHashSet<>();
        for (Ingredient ingredient : ingredients) {
            if (ingredient.isEmpty() || ingredient.isCustom()) continue;
            for (Ingredient.Value value : ingredient.getValues()) {
                List<ItemStack> group = new ArrayList<>();
                for (ItemStack candidate : value.getItems()) {
                    if (usable(stack, candidate) && seen.add(candidate.getItem())) group.add(candidate.copyWithCount(1));
                }
                if (!group.isEmpty() && groups.size() < MAX_GROUPS) groups.add(group);
            }
        }
        if (!groups.isEmpty()) return groups;

        for (Item other : BuiltInRegistries.ITEM) {
            ItemStack candidate = new ItemStack(other);
            if (candidate.isEmpty() || candidate.getItem() == item || !usable(stack, candidate)) continue;
            groups.add(List.of(candidate));
            if (groups.size() >= MAX_GROUPS) break;
        }
        return groups;
    }

    private static void addSafely(List<Ingredient> ingredients, Supplier<Ingredient> source) {
        try {
            Ingredient ingredient = source.get();
            if (ingredient != null) ingredients.add(ingredient);
        } catch (RuntimeException e) {
            SpicedCider.LOGGER.debug("Skipping a broken repair ingredient", e);
        }
    }

    private static boolean usable(ItemStack stack, ItemStack candidate) {
        if (candidate.isEmpty()) return false;
        try {
            if (!stack.getItem().isValidRepairItem(stack, candidate)) return false;
        } catch (RuntimeException e) {
            return false;
        }
        return !ReliableRemoverCompat.isLoaded() || !ReliableRemoverCompat.isHiddenFromViewers(candidate);
    }
}

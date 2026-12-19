package com.evandev.spicedcider.content.soap;

import com.evandev.spicedcider.compat.supplementaries.SoapyUndye;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public class Washing {
    public static final int SOAPY_WATER_PER_SOAP = 1000;
    public static final int WASHES_PER_SOAP = 256;
    private static final ResourceLocation SOAP = ResourceLocation.fromNamespaceAndPath("supplementaries", "soap");
    private static final String[] LABELS = {"Label1", "Label2", "Label3", "Label4"};
    private static final ResourceLocation ANTIQUE_INK = ResourceLocation.fromNamespaceAndPath("supplementaries", "antique_ink");
    public static final Map<ResourceLocation, ResourceLocation> CONVERSIONS = Map.of(
            ResourceLocation.withDefaultNamespace("sticky_piston"), ResourceLocation.withDefaultNamespace("piston"),
            ResourceLocation.fromNamespaceAndPath("create", "sticky_mechanical_piston"), ResourceLocation.fromNamespaceAndPath("create", "mechanical_piston"),
            ResourceLocation.fromNamespaceAndPath("spicedcider", "sticky_grappling_hook"), ResourceLocation.fromNamespaceAndPath("spicedcider", "grappling_hook"),
            ResourceLocation.fromNamespaceAndPath("supplementaries", "bamboo_spikes_tipped"), ResourceLocation.fromNamespaceAndPath("supplementaries", "bamboo_spikes"),
            ResourceLocation.fromNamespaceAndPath("supplementaries", "globe_sepia"), ResourceLocation.fromNamespaceAndPath("supplementaries", "globe"),
            ResourceLocation.fromNamespaceAndPath("blockbox", "rough_glass"), ResourceLocation.withDefaultNamespace("glass"),
            ResourceLocation.fromNamespaceAndPath("blockbox", "rough_glass_pane"), ResourceLocation.withDefaultNamespace("glass_pane"),
            ResourceLocation.withDefaultNamespace("filled_map"), ResourceLocation.withDefaultNamespace("map"),
            ResourceLocation.withDefaultNamespace("tipped_arrow"), ResourceLocation.withDefaultNamespace("arrow")
    );
    private static final ResourceLocation BLACKBOARD = ResourceLocation.fromNamespaceAndPath("supplementaries", "blackboard");

    public static boolean isSoap(ItemStack stack) {
        return !stack.isEmpty() && BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(SOAP);
    }

    public static int soapyCost(int count) {
        return Mth.ceil(count * (float) SOAPY_WATER_PER_SOAP / WASHES_PER_SOAP);
    }

    public static int affordable(int count, int soapy) {
        return Math.min(count, soapy * WASHES_PER_SOAP / SOAPY_WATER_PER_SOAP);
    }

    @Nullable
    public static ItemStack converted(ItemStack stack) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        ResourceLocation target = CONVERSIONS.get(id);
        if (target != null) {
            Item result = BuiltInRegistries.ITEM.getOptional(target).orElse(null);
            return result == null ? null : new ItemStack(result, stack.getCount());
        }
        if (id.equals(BLACKBOARD) && !stack.getComponentsPatch().isEmpty()) return new ItemStack(stack.getItem(), stack.getCount());
        return null;
    }

    @Nullable
    public static ItemStack soapyWashed(ItemStack stack) {
        if (stack.isEmpty()) return null;
        ItemStack converted = converted(stack);
        if (converted != null) return converted;
        if (ModList.get().isLoaded("supplementaries")) {
            ItemStack plain = SoapyUndye.undyed(stack);
            if (plain != null) return plain;
        }
        ItemStack clean = washed(stack);
        if (added(stack, DataComponents.TRIM)) {
            if (clean == null) clean = stack.copy();
            clean.remove(DataComponents.TRIM);
        }
        if (added(stack, DataComponents.LORE)) {
            if (clean == null) clean = stack.copy();
            clean.remove(DataComponents.LORE);
        }
        DataComponentType<?> antique = BuiltInRegistries.DATA_COMPONENT_TYPE.get(ANTIQUE_INK);
        if (antique != null && added(stack, antique)) {
            if (clean == null) clean = stack.copy();
            clean.remove(antique);
        }
        return clean;
    }

    private static boolean added(ItemStack stack, DataComponentType<?> type) {
        var patched = stack.getComponentsPatch().get(type);
        return patched != null && patched.isPresent();
    }

    @Nullable
    public static ItemStack washed(ItemStack stack) {
        if (stack.isEmpty()) return null;
        boolean changed = false;
        ItemStack result = stack.copy();
        if (result.is(ItemTags.DYEABLE) && result.has(DataComponents.DYED_COLOR)) {
            result.remove(DataComponents.DYED_COLOR);
            changed = true;
        }
        BannerPatternLayers patterns = result.get(DataComponents.BANNER_PATTERNS);
        if (result.is(ItemTags.BANNERS) && patterns != null && !patterns.layers().isEmpty()) {
            result.set(DataComponents.BANNER_PATTERNS, patterns.removeLast());
            changed = true;
        }
        if (result.getItem() instanceof BlockItem block && block.getBlock() instanceof ShulkerBoxBlock && !result.is(Items.SHULKER_BOX)) {
            result = result.transmuteCopy(Items.SHULKER_BOX, result.getCount());
            changed = true;
        }
        CustomData data = result.get(DataComponents.CUSTOM_DATA);
        if (data != null) {
            CompoundTag tag = data.copyTag();
            boolean labelled = false;
            for (String label : LABELS) {
                if (tag.contains(label)) {
                    tag.remove(label);
                    labelled = true;
                }
            }
            if (labelled) {
                if (tag.isEmpty()) result.remove(DataComponents.CUSTOM_DATA);
                else result.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
                changed = true;
            }
        }
        return changed ? result : null;
    }
}

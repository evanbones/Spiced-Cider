package com.evandev.spicedcider.content.soap;

import com.evandev.spicedcider.compat.supplementaries.SoapyUndye;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

public class Washing {
    public static final int SOAPY_WATER_PER_SOAP = 1000;
    public static final int WASHES_PER_SOAP = 256;
    private static final ResourceLocation SOAP = ResourceLocation.fromNamespaceAndPath("supplementaries", "soap");
    private static final String[] LABELS = {"Label1", "Label2", "Label3", "Label4"};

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
    public static ItemStack soapyWashed(ItemStack stack) {
        if (stack.isEmpty()) return null;
        if (ModList.get().isLoaded("supplementaries")) {
            ItemStack plain = SoapyUndye.undyed(stack);
            if (plain != null) return plain;
        }
        ItemStack clean = washed(stack);
        if (stack.has(DataComponents.TRIM)) {
            if (clean == null) clean = stack.copy();
            clean.remove(DataComponents.TRIM);
        }
        return clean;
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

package com.evandev.spicedcider.client.models.armor;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

import java.util.Arrays;

public class BronzeArmor {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "textures/models/armor/bronze.png");
    private static final String[] PIECES = {"helmet", "chestplate", "boots"};
    private static Item[] items = {};
    private static BronzeArmorModel model;

    public static void register(RegisterClientExtensionsEvent event) {
        items = Arrays.stream(PIECES)
                .flatMap(piece -> BuiltInRegistries.ITEM.getOptional(ResourceLocation.fromNamespaceAndPath("modestmining", "bronze_" + piece)).stream())
                .filter(item -> !event.isItemRegistered(item))
                .toArray(Item[]::new);
        if (items.length == 0) return;
        event.registerItem(new IClientItemExtensions() {
            @Override
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
                return active(entity) ? model().over(original) : original;
            }
        }, items);
    }

    private static boolean active(Entity entity) {
        return SpicedCiderConfig.clientOr(SpicedCiderConfig.CLIENT.bronzeArmorModel, false) && !(entity instanceof LivingEntity living && living.isBaby());
    }

    private static BronzeArmorModel model() {
        if (model == null) model = new BronzeArmorModel(BronzeArmorModel.createLayer().bakeRoot());
        return model;
    }

    public static ResourceLocation texture(ResourceLocation texture, Entity entity, ItemStack stack) {
        for (Item item : items) {
            if (stack.is(item)) return active(entity) ? TEXTURE : texture;
        }
        return texture;
    }
}

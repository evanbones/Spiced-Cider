package com.evandev.spicedcider.mixin.jade;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import snownee.jade.addon.harvest.SimpleToolHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@IfModLoaded("jade")
@Mixin(value = SimpleToolHandler.class, remap = false)
public class JadeHarvestToolTierMixin {

    @Unique
    private static final Map<Item, String> spicedcider$REPLACEMENTS = Map.ofEntries(
            Map.entry(Items.WOODEN_PICKAXE, "modestmining:flint_mattock"),
            Map.entry(Items.WOODEN_AXE, "modestmining:flint_hatchet"),
            Map.entry(Items.WOODEN_SHOVEL, "modestmining:flint_spade"),
            Map.entry(Items.WOODEN_HOE, "modestmining:flint_hoe"),
            Map.entry(Items.WOODEN_SWORD, "modestmining:flint_blade"),
            Map.entry(Items.STONE_PICKAXE, "minecraft:copper_pickaxe"),
            Map.entry(Items.STONE_AXE, "minecraft:copper_axe"),
            Map.entry(Items.STONE_SHOVEL, "minecraft:copper_shovel"),
            Map.entry(Items.STONE_HOE, "minecraft:copper_hoe"),
            Map.entry(Items.IRON_PICKAXE, "alloyed:steel_pickaxe"),
            Map.entry(Items.IRON_AXE, "alloyed:steel_axe"),
            Map.entry(Items.IRON_SHOVEL, "alloyed:steel_shovel"),
            Map.entry(Items.IRON_HOE, "alloyed:steel_hoe"));

    @ModifyVariable(method = "create(Lnet/minecraft/resources/ResourceLocation;Ljava/util/List;Z)Lsnownee/jade/addon/harvest/SimpleToolHandler;", at = @At("HEAD"), argsOnly = true)
    private static List<Item> spicedcider$useTierTools(List<Item> tools) {
        List<Item> result = new ArrayList<>(tools.size());
        Item deferredGold = null;
        for (Item tool : tools) {
            String id = spicedcider$REPLACEMENTS.get(tool);
            Item replacement = id == null ? tool : BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(id)).orElse(tool);
            if (deferredGold == null && result.size() == 1 && BuiltInRegistries.ITEM.getKey(tool).getPath().startsWith("golden_")) {
                deferredGold = tool;
                continue;
            }
            result.add(replacement);
            if (deferredGold != null) {
                result.add(deferredGold);
                deferredGold = null;
            }
        }
        if (deferredGold != null) {
            result.add(deferredGold);
        }
        return result;
    }
}

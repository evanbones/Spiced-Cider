package com.evandev.spicedcider.content.loot;

import com.evandev.spicedcider.registry.ModLootFunctions;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.fml.ModList;

import java.util.List;

public class FieldGuidePageFunction extends LootItemConditionalFunction {
    public static final MapCodec<FieldGuidePageFunction> CODEC = RecordCodecBuilder.mapCodec(instance -> commonFields(instance).and(instance.group(
            ResourceLocation.CODEC.listOf().optionalFieldOf("categories", List.of()).forGetter(f -> f.categories),
            ResourceLocation.CODEC.listOf().optionalFieldOf("exclude_categories", List.of()).forGetter(f -> f.excludeCategories)
    )).apply(instance, FieldGuidePageFunction::new));

    private final List<ResourceLocation> categories;
    private final List<ResourceLocation> excludeCategories;

    private FieldGuidePageFunction(List<LootItemCondition> conditions, List<ResourceLocation> categories, List<ResourceLocation> excludeCategories) {
        super(conditions);
        this.categories = categories;
        this.excludeCategories = excludeCategories;
    }

    @Override
    public LootItemFunctionType<FieldGuidePageFunction> getType() {
        return ModLootFunctions.FIELD_GUIDE_PAGE.get();
    }

    @Override
    protected ItemStack run(ItemStack stack, LootContext context) {
        if (!ModList.get().isLoaded("fieldguide")) return stack;
        return FieldGuidePages.fill(stack, context, categories, excludeCategories);
    }
}

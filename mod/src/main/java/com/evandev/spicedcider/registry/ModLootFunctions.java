package com.evandev.spicedcider.registry;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.content.loot.FieldGuidePageFunction;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModLootFunctions {
    public static final DeferredRegister<LootItemFunctionType<?>> LOOT_FUNCTION_TYPES =
            DeferredRegister.create(Registries.LOOT_FUNCTION_TYPE, SpicedCider.MOD_ID);

    public static final DeferredHolder<LootItemFunctionType<?>, LootItemFunctionType<FieldGuidePageFunction>> FIELD_GUIDE_PAGE =
            LOOT_FUNCTION_TYPES.register("field_guide_page", () -> new LootItemFunctionType<>(FieldGuidePageFunction.CODEC));
}

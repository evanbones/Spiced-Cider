package com.evandev.spicedcider.registry;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.content.advancement.AttributeBaseValueTrigger;
import com.evandev.spicedcider.content.advancement.SluiceSiftTrigger;
import com.evandev.spicedcider.content.advancement.WorkstoneProcessTrigger;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.critereon.PlayerTrigger;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModCriteria {
    public static final DeferredRegister<CriterionTrigger<?>> TRIGGERS =
            DeferredRegister.create(Registries.TRIGGER_TYPE, SpicedCider.MOD_ID);

    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> FIELD_GUIDE_SCAN =
            TRIGGERS.register("field_guide_scan", PlayerTrigger::new);

    public static final DeferredHolder<CriterionTrigger<?>, WorkstoneProcessTrigger> WORKSTONE_PROCESS =
            TRIGGERS.register("workstone_process", WorkstoneProcessTrigger::new);

    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> CAMPFIRE_LIT =
            TRIGGERS.register("campfire_lit", PlayerTrigger::new);

    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> FISH_TRAP_CATCH =
            TRIGGERS.register("fish_trap_catch", PlayerTrigger::new);

    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> PANNED =
            TRIGGERS.register("panned", PlayerTrigger::new);

    public static final DeferredHolder<CriterionTrigger<?>, SluiceSiftTrigger> SLUICE_SIFT =
            TRIGGERS.register("sluice_sift", SluiceSiftTrigger::new);

    public static final DeferredHolder<CriterionTrigger<?>, AttributeBaseValueTrigger> ATTRIBUTE_BASE_VALUE =
            TRIGGERS.register("attribute_base_value", AttributeBaseValueTrigger::new);
}

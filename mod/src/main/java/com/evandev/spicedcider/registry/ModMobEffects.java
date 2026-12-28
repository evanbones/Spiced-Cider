package com.evandev.spicedcider.registry;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.compat.modestmeals.StaminaAttributes;
import com.evandev.spicedcider.content.effect.ComfortEffect;
import com.evandev.spicedcider.content.effect.LureEffect;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModMobEffects {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, SpicedCider.MOD_ID);

    public static final DeferredHolder<MobEffect, MobEffect> LURE = MOB_EFFECTS.register("lure", LureEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> COMFORT = MOB_EFFECTS.register("comfort", ComfortEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> INVIGORATED = MOB_EFFECTS.register("invigorated", () -> StaminaAttributes.multiplyRegen(new BeneficialEffect(0xF2C230), "invigorated"));

    private static class BeneficialEffect extends MobEffect {
        BeneficialEffect(int color) {
            super(MobEffectCategory.BENEFICIAL, color);
        }
    }
}

package com.evandev.spicedcider.compat.modestmeals;

import com.evandev.modest_meals.attribute.ModAttributes;
import com.evandev.spicedcider.SpicedCider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.neoforged.fml.ModList;

public class StaminaAttributes {
    public static MobEffect multiplyRegen(MobEffect effect, String name) {
        return ModList.get().isLoaded("modest_meals") ? Bridge.multiplyRegen(effect, name) : effect;
    }

    private static class Bridge {
        static MobEffect multiplyRegen(MobEffect effect, String name) {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "effect." + name);
            return effect.addAttributeModifier(ModAttributes.STAMINA_REGEN, id, 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        }
    }
}

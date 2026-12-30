package com.evandev.spicedcider.compat.quark;

import com.evandev.spicedcider.SpicedCider;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.TargetedConditionalEffect;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import net.minecraft.world.item.enchantment.effects.Ignite;
import net.neoforged.fml.ModList;
import org.violetmoon.quark.content.tweaks.module.GoldToolsHaveFortuneModule;

import java.util.ArrayList;
import java.util.List;

public class BakedEnchantmentEffects {
    private static final boolean QUARK = ModList.get().isLoaded("quark");
    private static final double PROTECTION_PERCENT = 4.0;
    private static final double ARROW_BASE_DAMAGE = 2.0;
    private static final ResourceLocation LUNGE = ResourceLocation.withDefaultNamespace("lunge");
    private static final ResourceLocation OBEDIENCE = ResourceLocation.fromNamespaceAndPath("allurement", "obedience");

    public record Effect(ResourceLocation icon, String amount) {
    }

    public static List<Effect> of(ItemStack stack, HolderLookup.Provider registries) {
        return QUARK ? Baked.of(stack, registries) : List.of();
    }

    private static Effect describe(Holder<Enchantment> holder, int level) {
        Enchantment enchantment = holder.value();
        if (holder.is(Enchantments.FEATHER_FALLING)) return percent("fall_protection", sum(enchantment, EnchantmentEffectComponents.DAMAGE_PROTECTION, level) * PROTECTION_PERCENT);
        if (holder.is(Enchantments.FIRE_PROTECTION)) return percent("fire_protection", sum(enchantment, EnchantmentEffectComponents.DAMAGE_PROTECTION, level) * PROTECTION_PERCENT);
        if (holder.is(Enchantments.PROJECTILE_PROTECTION)) return percent("projectile_protection", sum(enchantment, EnchantmentEffectComponents.DAMAGE_PROTECTION, level) * PROTECTION_PERCENT);
        if (holder.is(Enchantments.POWER)) return percent("arrow_damage", sum(enchantment, EnchantmentEffectComponents.DAMAGE, level) / ARROW_BASE_DAMAGE * 100.0);
        if (holder.is(Enchantments.FIRE_ASPECT)) {
            double seconds = 0.0;
            for (TargetedConditionalEffect<?> effect : enchantment.getEffects(EnchantmentEffectComponents.POST_ATTACK)) {
                if (effect.effect() instanceof Ignite ignite) seconds += ignite.duration().calculate(level);
            }
            return new Effect(icon("fire_aspect"), number(seconds) + "s");
        }
        if (holder.is(Enchantments.LOYALTY)) return plus("return_speed", sum(enchantment, EnchantmentEffectComponents.TRIDENT_RETURN_ACCELERATION, level));
        if (holder.is(Enchantments.LOOTING)) return plus("mob_loot", level);
        if (holder.is(Enchantments.FORTUNE)) return plus("block_loot", level);
        if (holder.is(LUNGE)) return plus("lunge", level);
        if (holder.is(OBEDIENCE)) return new Effect(icon("obedience"), "");
        return null;
    }

    private static double sum(Enchantment enchantment, DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>> type, int level) {
        float value = 0.0F;
        for (ConditionalEffect<EnchantmentValueEffect> effect : enchantment.getEffects(type)) {
            value = effect.effect().process(level, RandomSource.create(0L), value);
        }
        return value;
    }

    private static Effect percent(String icon, double amount) {
        return new Effect(icon(icon), "+" + number(amount) + "%");
    }

    private static Effect plus(String icon, double amount) {
        return new Effect(icon(icon), "+" + number(amount));
    }

    private static String number(double amount) {
        return ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(amount);
    }

    private static ResourceLocation icon(String path) {
        return ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, path);
    }

    private static class Baked {
        private static List<Effect> of(ItemStack stack, HolderLookup.Provider registries) {
            Object2IntMap<ResourceKey<Enchantment>> baked = GoldToolsHaveFortuneModule.staticEnabled ? GoldToolsHaveFortuneModule.BUILTIN_ENCHANTMENTS.get(stack.getItem()) : null;
            if (baked == null) return List.of();
            HolderLookup.RegistryLookup<Enchantment> lookup = registries.lookupOrThrow(Registries.ENCHANTMENT);
            List<Effect> effects = new ArrayList<>();
            for (Object2IntMap.Entry<ResourceKey<Enchantment>> entry : baked.object2IntEntrySet()) {
                lookup.get(entry.getKey()).ifPresent(holder -> {
                    if (stack.getTagEnchantments().getLevel(holder) >= entry.getIntValue()) return;
                    Effect effect = describe(holder, entry.getIntValue());
                    if (effect != null) effects.add(effect);
                });
            }
            return effects;
        }
    }
}

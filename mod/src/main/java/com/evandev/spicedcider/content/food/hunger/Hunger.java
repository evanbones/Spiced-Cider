package com.evandev.spicedcider.content.food.hunger;

import com.evandev.spicedcider.compat.modestmeals.HungerStamina;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.content.food.FoodTiers;
import com.evandev.spicedcider.networking.HungerPayload;
import com.evandev.spicedcider.registry.ModAttachments;
import com.evandev.spicedcider.registry.ModTags;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.PacketDistributor;

public final class Hunger {
    public enum Band {SLOW, NORMAL, FAST}

    private static final ResourceLocation HEALTH_NO_REGEN = ResourceLocation.fromNamespaceAndPath("modest_meals", "health_no_regen");
    private static Boolean modestMeals;

    public static boolean enabled() {
        if (modestMeals == null) modestMeals = ModList.get().isLoaded("modest_meals");
        return modestMeals && SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.hungerBar, false);
    }

    public static FoodTiers.Hunger settings() {
        return FoodTiers.get().hunger();
    }

    public static HungerData get(Player player) {
        HungerData data = player.getData(ModAttachments.HUNGER);
        if (!data.initialized) {
            data.initialized = true;
            data.pips = settings().start();
        }
        return data;
    }

    public static int shown(Player player) {
        return Mth.clamp(Mth.ceil(get(player).pips - 0.001F), 0, settings().max());
    }

    public static Band band(Player player) {
        int pips = shown(player);
        if (pips <= settings().slowBelow()) return Band.SLOW;
        return pips > settings().fastAbove() ? Band.FAST : Band.NORMAL;
    }

    public static float regainMultiplier(Player player) {
        return switch (band(player)) {
            case SLOW -> settings().slowRegain();
            case NORMAL -> 1.0F;
            case FAST -> settings().fastRegain();
        };
    }

    public static boolean hasRoom(Player player) {
        return shown(player) < settings().max();
    }

    public static boolean canEat(Player player, ItemStack stack) {
        return shown(player) < FoodTiers.get().hungerCap(stack);
    }

    public static void feed(Player player, float points, String foodId) {
        ResourceLocation id = ResourceLocation.tryParse(foodId);
        ItemStack stack = id == null ? ItemStack.EMPTY : new ItemStack(BuiltInRegistries.ITEM.get(id));
        feed(player, points, FoodTiers.get().hungerCap(stack));
    }

    public static void feed(Player player, float points, int cap) {
        HungerData data = get(player);
        if (points <= 0 || data.pips >= cap) return;
        data.pips = Math.min(cap, data.pips + points);
        sync(player, data);
    }

    public static void onDamage(Player player, DamageSource source) {
        HungerData data = get(player);
        FoodTiers.Hunger settings = settings();
        int ticks = source.is(ModTags.DamageTypes.BRIEF_ADRENALINE) ? settings.briefAdrenalineTicks() : settings.adrenalineTicks();
        if (ticks > data.adrenaline) {
            data.adrenaline = ticks;
            sync(player, data);
        }
    }

    public static void tick(ServerPlayer player) {
        HungerData data = get(player);
        FoodTiers.Hunger settings = settings();
        chargeExertion(player, data, settings);
        if (data.adrenaline > 0) {
            data.adrenaline--;
            data.healTimer = 0;
        } else {
            heal(player, data, settings);
        }
        if (Mth.ceil(data.pips - 0.001F) != Mth.ceil(data.syncedPips - 0.001F)
                || (data.adrenaline > 0) != (data.syncedAdrenaline > 0)
                || data.feeding != data.syncedFeeding
                || player.tickCount % 100 == 0) {
            sync(player, data);
        }
    }

    private static void chargeExertion(ServerPlayer player, HungerData data, FoodTiers.Hunger settings) {
        int stamina = HungerStamina.remaining(player);
        int last = data.lastStamina;
        data.lastStamina = stamina;
        if (last < 0 || stamina <= last || settings.costPerStaminaRefill() <= 0) return;
        if (player.getAbilities().invulnerable) return;
        float share = (stamina - last) / (float) Math.max(1, HungerStamina.duration(player));
        if (share > 0.25F) return;
        data.pips = Math.max(0.0F, data.pips - share * settings.costPerStaminaRefill());
    }

    private static void heal(ServerPlayer player, HungerData data, FoodTiers.Hunger settings) {
        float missing = player.getMaxHealth() - player.getHealth();
        if (missing <= 0 || player.isDeadOrDying() || noRegen(player)) {
            data.feeding = false;
            data.healTimer = 0;
            data.scratchTimer = 0;
            return;
        }
        if (missing > settings.scratchHealth()) data.feeding = true;
        if (data.feeding && data.pips >= 1.0F) {
            data.scratchTimer = 0;
            if (++data.healTimer >= settings.healInterval()) {
                data.healTimer = 0;
                data.pips -= 1.0F;
                player.heal(1.0F);
            }
            return;
        }
        data.healTimer = 0;
        if (settings.scratchInterval() <= 0) return;
        if (++data.scratchTimer >= settings.scratchInterval()) {
            data.scratchTimer = 0;
            player.heal(1.0F);
        }
    }

    private static boolean noRegen(ServerPlayer player) {
        if (!player.serverLevel().getGameRules().getBoolean(GameRules.RULE_NATURAL_REGENERATION)) return true;
        return BuiltInRegistries.MOB_EFFECT.getHolder(HEALTH_NO_REGEN).map(player::hasEffect).orElse(false);
    }

    public static void sync(Player player) {
        sync(player, get(player));
    }

    private static void sync(Player player, HungerData data) {
        if (!(player instanceof ServerPlayer serverPlayer) || serverPlayer.connection == null) return;
        data.syncedPips = data.pips;
        data.syncedAdrenaline = data.adrenaline;
        data.syncedFeeding = data.feeding;
        PacketDistributor.sendToPlayer(serverPlayer, new HungerPayload(data.pips, data.adrenaline, data.feeding));
    }
}

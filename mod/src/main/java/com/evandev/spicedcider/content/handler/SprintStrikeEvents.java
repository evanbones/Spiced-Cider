package com.evandev.spicedcider.content.handler;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class SprintStrikeEvents {
    public static final TagKey<Item> SPRINT_STRIKE_WEAPONS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "sprint_strike_weapons"));
    private static final float BONUS_DAMAGE = 2.0F;

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (!SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.sprintStrikes, false)) return;
        DamageSource source = event.getSource();
        if (!(source.getEntity() instanceof Player player) || source.getDirectEntity() != player) return;
        if (!player.isSprinting()) return;
        ItemStack weapon = source.getWeaponItem();
        if (weapon == null || weapon.isEmpty()) weapon = player.getMainHandItem();
        if (!weapon.is(SPRINT_STRIKE_WEAPONS)) return;
        event.setAmount(event.getAmount() + BONUS_DAMAGE);
    }
}

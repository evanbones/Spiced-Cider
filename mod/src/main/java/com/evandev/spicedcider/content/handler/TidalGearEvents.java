package com.evandev.spicedcider.content.handler;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.registry.ModTags;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class TidalGearEvents {
    private static final float WET_BONUS_DAMAGE = 2.0F;
    private static final double OXYGEN_PER_PIECE = 1.0;

    public static boolean enabled() {
        return SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.tidalPrismarite, false);
    }

    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        if (!enabled()) return;
        Player player = event.getEntity();
        if (!player.getMainHandItem().is(ModTags.Items.TIDAL_TOOLS) || !player.isInWaterRainOrBubble()) return;
        float speed = event.getNewSpeed();
        if (player.isEyeInFluid(FluidTags.WATER)) {
            double submerged = player.getAttributeValue(Attributes.SUBMERGED_MINING_SPEED);
            if (submerged > 0.0 && submerged < 1.0) speed /= (float) submerged;
        }
        if (!player.onGround()) speed *= 5.0F;
        event.setNewSpeed(speed);
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (!enabled()) return;
        DamageSource source = event.getSource();
        if (!(source.getEntity() instanceof LivingEntity attacker) || source.getDirectEntity() != attacker) return;
        ItemStack weapon = source.getWeaponItem();
        if (weapon == null || weapon.isEmpty()) weapon = attacker.getMainHandItem();
        if (!weapon.is(ModTags.Items.TIDAL_TOOLS)) return;
        if (!attacker.isInWaterRainOrBubble() && !event.getEntity().isInWaterRainOrBubble()) return;
        event.setAmount(event.getAmount() + WET_BONUS_DAMAGE);
    }

    @SubscribeEvent
    public static void onAttributeModifiers(ItemAttributeModifierEvent event) {
        if (!enabled()) return;
        ItemStack stack = event.getItemStack();
        if (!stack.is(ModTags.Items.TIDAL_ARMOR) || !(stack.getItem() instanceof ArmorItem armor)) return;
        event.removeIf(entry -> entry.modifier().id().getNamespace().equals("modestmining") && entry.modifier().id().getPath().endsWith("_magic_resistance"));
        EquipmentSlotGroup slot = EquipmentSlotGroup.bySlot(armor.getEquipmentSlot());
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "tidal_armor_oxygen." + slot.getSerializedName());
        event.addModifier(Attributes.OXYGEN_BONUS, new AttributeModifier(id, OXYGEN_PER_PIECE, AttributeModifier.Operation.ADD_VALUE), slot);
    }

    public static boolean hasUnderwaterSight(LivingEntity entity) {
        return enabled() && entity.isEyeInFluid(FluidTags.WATER) && entity.getItemBySlot(EquipmentSlot.HEAD).is(ModTags.Items.TIDAL_ARMOR);
    }
}

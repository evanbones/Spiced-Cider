package com.evandev.spicedcider.content.handler;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.registry.ModTags;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.Donkey;
import net.minecraft.world.entity.animal.horse.Mule;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

import java.util.List;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class StaticHorseStatsEvents {
    private static final ResourceLocation SPEED_ID = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "static_horse_speed");
    private static final ResourceLocation JUMP_ID = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "static_horse_jump");
    private static final ResourceLocation HEALTH_ID = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "static_horse_health");

    @SubscribeEvent
    public static void onJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof AbstractHorse horse)) return;
        if (!horse.getType().is(ModTags.EntityTypes.STATIC_HORSE_STATS)) return;
        boolean enabled = SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.staticHorseStats, false);
        double speed;
        double jump;
        double health;
        if (horse instanceof Donkey) {
            speed = SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.staticDonkeySpeed, 0.175);
            jump = SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.staticDonkeyJump, 0.5);
            health = SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.staticDonkeyHealth, 30.0);
        } else if (horse instanceof Mule) {
            speed = SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.staticMuleSpeed, 0.175);
            jump = SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.staticMuleJump, 0.5);
            health = SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.staticMuleHealth, 30.0);
        } else {
            speed = SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.staticHorseSpeed, 0.3375);
            jump = SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.staticHorseJump, 1.0);
            health = SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.staticHorseHealth, 30.0);
        }
        apply(horse, Attributes.MOVEMENT_SPEED, SPEED_ID, enabled, speed);
        apply(horse, Attributes.JUMP_STRENGTH, JUMP_ID, enabled, jump);
        applyHealth(horse, enabled, health);
    }

    public static double fixedOffset(AbstractHorse horse, Holder<Attribute> attribute) {
        AttributeInstance instance = horse.getAttribute(attribute);
        if (instance == null) return 0.0;
        double offset = 0.0;
        for (ResourceLocation id : List.of(SPEED_ID, JUMP_ID, HEALTH_ID)) {
            AttributeModifier modifier = instance.getModifier(id);
            if (modifier != null) offset += modifier.amount();
        }
        return offset;
    }

    private static void applyHealth(AbstractHorse horse, boolean enabled, double target) {
        AttributeInstance instance = horse.getAttribute(Attributes.MAX_HEALTH);
        if (instance == null) return;
        float before = horse.getMaxHealth();
        if (enabled) {
            instance.addOrReplacePermanentModifier(new AttributeModifier(HEALTH_ID, target - instance.getBaseValue(), AttributeModifier.Operation.ADD_VALUE));
        } else {
            instance.removeModifier(HEALTH_ID);
        }
        if (horse.getMaxHealth() != before) horse.setHealth(horse.getHealth() * horse.getMaxHealth() / before);
    }

    private static void apply(AbstractHorse horse, Holder<Attribute> attribute, ResourceLocation id, boolean enabled, double target) {
        AttributeInstance instance = horse.getAttribute(attribute);
        if (instance == null) return;
        if (enabled) {
            instance.addOrUpdateTransientModifier(new AttributeModifier(id, target - instance.getBaseValue(), AttributeModifier.Operation.ADD_VALUE));
        } else {
            instance.removeModifier(id);
        }
    }
}

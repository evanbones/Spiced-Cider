package com.evandev.spicedcider.compat.farmersdelight;

import com.evandev.spicedcider.SpicedCider;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class RottenTomatoHits {
    private static final ResourceLocation ROTTEN_TOMATO = ResourceLocation.fromNamespaceAndPath("farmersdelight", "rotten_tomato");
    private static final ResourceLocation ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "adventure/booooo");
    private static final int BLINDNESS_TICKS = 100;

    @SubscribeEvent
    public static void onImpact(ProjectileImpactEvent event) {
        Projectile projectile = event.getProjectile();
        if (projectile.level().isClientSide() || !(event.getRayTraceResult() instanceof EntityHitResult hit)) return;
        if (!ROTTEN_TOMATO.equals(BuiltInRegistries.ENTITY_TYPE.getKey(projectile.getType()))) return;
        if (!(hit.getEntity() instanceof Mob mob)) return;
        mob.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, BLINDNESS_TICKS), projectile.getOwner());
        if (projectile.getOwner() instanceof ServerPlayer player) {
            AdvancementHolder advancement = player.server.getAdvancements().get(ADVANCEMENT);
            if (advancement != null) player.getAdvancements().award(advancement, "booooo");
        }
    }
}

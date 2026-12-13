package com.evandev.spicedcider.compat.nirvana;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Creeper;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class HighCreepers {
    private static final ResourceLocation PEACE = ResourceLocation.fromNamespaceAndPath("nirvana", "peace");
    private static final ResourceLocation REEFER = ResourceLocation.fromNamespaceAndPath("nirvana", "reefer");
    private static final TagKey<EntityType<?>> CREEPER_LIKE = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("nirvana", "creeper_like"));

    @SubscribeEvent
    public static void onEffectAdded(MobEffectEvent.Added event) {
        if (!(event.getEntity() instanceof Creeper creeper) || creeper.level().isClientSide()) return;
        if (!event.getEffectInstance().getEffect().is(PEACE)) return;
        if (!creeper.getType().is(CREEPER_LIKE)) return;
        if (!SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.nirvanaHighCreepers, false)) return;
        EntityType<?> reefer = BuiltInRegistries.ENTITY_TYPE.getOptional(REEFER).orElse(null);
        if (reefer == null || creeper.getType() == reefer) return;
        MinecraftServer server = creeper.getServer();
        if (server == null) return;
        server.tell(new TickTask(server.getTickCount(), () -> convert(creeper, reefer)));
    }

    @SuppressWarnings("unchecked")
    private static void convert(Creeper creeper, EntityType<?> reefer) {
        if (creeper.isRemoved()) return;
        creeper.convertTo((EntityType<? extends Mob>) reefer, true);
    }
}

package com.evandev.spicedcider.content.advancement;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.registry.ModCriteria;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Optional;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class AttributeBaseValueTrigger extends SimpleCriterionTrigger<AttributeBaseValueTrigger.TriggerInstance> {
    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer player) {
        trigger(player, instance -> instance.matches(player));
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && player.tickCount % 20 == 0) {
            ModCriteria.ATTRIBUTE_BASE_VALUE.get().trigger(player);
        }
    }

    public record TriggerInstance(Optional<ContextAwarePredicate> player, Holder<Attribute> attribute,
                                  double min) implements SimpleCriterionTrigger.SimpleInstance {
        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
                BuiltInRegistries.ATTRIBUTE.holderByNameCodec().fieldOf("attribute").forGetter(TriggerInstance::attribute),
                Codec.DOUBLE.fieldOf("min").forGetter(TriggerInstance::min)
        ).apply(instance, TriggerInstance::new));

        public boolean matches(ServerPlayer player) {
            AttributeInstance instance = player.getAttribute(attribute);
            return instance != null && instance.getBaseValue() >= min;
        }
    }
}

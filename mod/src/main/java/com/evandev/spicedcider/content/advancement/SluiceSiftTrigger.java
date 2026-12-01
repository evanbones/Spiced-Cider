package com.evandev.spicedcider.content.advancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.FluidPredicate;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

public class SluiceSiftTrigger extends SimpleCriterionTrigger<SluiceSiftTrigger.TriggerInstance> {
    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer player, ServerLevel level, BlockPos fluidPos, ItemStack result) {
        trigger(player, instance -> instance.matches(level, fluidPos, result));
    }

    public record TriggerInstance(Optional<ContextAwarePredicate> player, Optional<FluidPredicate> fluid,
                                  Optional<ItemPredicate> item) implements SimpleCriterionTrigger.SimpleInstance {
        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
                FluidPredicate.CODEC.optionalFieldOf("fluid").forGetter(TriggerInstance::fluid),
                ItemPredicate.CODEC.optionalFieldOf("item").forGetter(TriggerInstance::item)
        ).apply(instance, TriggerInstance::new));

        public boolean matches(ServerLevel level, BlockPos fluidPos, ItemStack result) {
            return fluid.map(predicate -> predicate.matches(level, fluidPos)).orElse(true)
                    && item.map(predicate -> predicate.test(result)).orElse(true);
        }
    }
}

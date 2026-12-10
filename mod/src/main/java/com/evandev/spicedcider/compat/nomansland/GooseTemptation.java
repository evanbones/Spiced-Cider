package com.evandev.spicedcider.compat.nomansland;

import com.evandev.spicedcider.SpicedCider;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.ai.sensing.TemptingSensor;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class GooseTemptation {
    public static final DeferredRegister<SensorType<?>> SENSOR_TYPES = DeferredRegister.create(Registries.SENSOR_TYPE, SpicedCider.MOD_ID);
    public static final DeferredHolder<SensorType<?>, SensorType<TemptingSensor>> GOOSE_TEMPTATIONS = SENSOR_TYPES.register("goose_temptations",
            () -> new SensorType<>(() -> new TemptingSensor(stack -> stack.is(Items.PUMPKIN_SEEDS))));
}

package com.evandev.spicedcider.config;

import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.jetbrains.annotations.NotNull;

public record BoatloadConfigCondition(String value) implements ICondition {
    public static final MapCodec<BoatloadConfigCondition> CODEC = Codec.STRING.fieldOf("value")
            .xmap(BoatloadConfigCondition::new, BoatloadConfigCondition::value);

    private static final ResourceLocation CONFIG = ResourceLocation.fromNamespaceAndPath("boatload", "config");

    @Override
    public boolean test(@NotNull IContext context) {
        if (!ModList.get().isLoaded("boatload")) return false;
        MapCodec<? extends ICondition> codec = NeoForgeRegistries.CONDITION_SERIALIZERS.get(CONFIG);
        if (codec == null) return false;
        JsonObject json = new JsonObject();
        json.addProperty("value", value);
        return codec.codec().parse(JsonOps.INSTANCE, json).result()
                .map(condition -> condition.test(context))
                .orElse(false);
    }

    @Override
    public @NotNull MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}

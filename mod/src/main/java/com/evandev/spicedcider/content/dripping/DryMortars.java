package com.evandev.spicedcider.content.dripping;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class DryMortars {
    private static final ResourceLocation MORTAR = ResourceLocation.fromNamespaceAndPath("manual_labour", "mortar");
    @Nullable
    private static final Method CONFIG_GETTER;
    @Nullable
    private static final Field BREWING_OPTION;

    static {
        Method getter = null;
        Field option = null;
        if (ModList.get().isLoaded("manual_labour") && ModList.get().isLoaded("create")) {
            try {
                Class<?> config = Class.forName("com.evandev.manual_labour.config.ModConfig");
                getter = config.getMethod("get");
                option = config.getField("useCreateBrewingRecipes");
            } catch (ReflectiveOperationException ignored) {
            }
        }
        CONFIG_GETTER = getter;
        BREWING_OPTION = option;
    }

    public static boolean enabled() {
        return SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.dryMortars, false) && !brewing();
    }

    public static boolean brewing() {
        if (BREWING_OPTION == null) return false;
        try {
            return BREWING_OPTION.getBoolean(CONFIG_GETTER.invoke(null));
        } catch (ReflectiveOperationException e) {
            return false;
        }
    }

    public static boolean rejectsDrips(BlockState state) {
        return enabled() && MORTAR.equals(BuiltInRegistries.BLOCK.getKey(state.getBlock()));
    }
}

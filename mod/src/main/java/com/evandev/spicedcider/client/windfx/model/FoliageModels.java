package com.evandev.spicedcider.client.windfx.model;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.client.windfx.compat.FoliageLazyModelWrapping;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.ModelEvent;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class FoliageModels {
    private static final String CONTINUITY = "me.pepperbell.continuity.";
    private static final String CONNECTED_TEXTURES = "team.chisel.ctm.";
    private static final String SNOW_REAL_MAGIC = "snownee.snow.client.model.";
    private static final String EMISSIVE_WRAPPER = "com.blackgear.vanillabackport.core.neoforge.emissive.EmissiveModelWrapper";
    private static final Set<String> WARNED = ConcurrentHashMap.newKeySet();
    private static final ClassValue<Optional<Method>> ADAPTER_METHOD = new ClassValue<>() {
        @Override
        protected Optional<Method> computeValue(Class<?> type) {
            try {
                Method method = type.getMethod("isVanillaAdapter");
                return method.getReturnType() == boolean.class ? Optional.of(method) : Optional.empty();
            } catch (NoSuchMethodException | RuntimeException exception) {
                return Optional.empty();
            }
        }
    };
    private static final ClassValue<List<Field>> MODEL_FIELDS = new ClassValue<>() {
        @Override
        protected List<Field> computeValue(Class<?> type) {
            List<Field> fields = new ArrayList<>();
            for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field field : c.getDeclaredFields()) {
                    if (Modifier.isStatic(field.getModifiers()) || !BakedModel.class.isAssignableFrom(field.getType())) continue;
                    try {
                        field.setAccessible(true);
                        fields.add(field);
                    } catch (RuntimeException exception) {
                        warn(type.getName(), exception);
                    }
                }
            }
            return fields;
        }
    };
    private static final ClassValue<Optional<Field>> WRAPPED_FIELD = new ClassValue<>() {
        @Override
        protected Optional<Field> computeValue(Class<?> type) {
            for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
                try {
                    Field field = c.getDeclaredField("wrapped");
                    if (!BakedModel.class.isAssignableFrom(field.getType())) continue;
                    field.setAccessible(true);
                    return Optional.of(field);
                } catch (NoSuchFieldException ignored) {
                } catch (RuntimeException exception) {
                    warn(type.getName(), exception);
                    return Optional.empty();
                }
            }
            return Optional.empty();
        }
    };

    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        if (ModList.get().isLoaded("modernfix") && FoliageLazyModelWrapping.bakesLazily(event.getModelBakery())) return;
        event.getModels().replaceAll(FoliageModels::wrapLocation);
    }

    public static boolean eligible(ModelResourceLocation location) {
        if ("inventory".equals(location.variant())) return false;
        Optional<Block> block = BuiltInRegistries.BLOCK.getOptional(location.id());
        if (block.isEmpty()) return false;
        return !(block.get() instanceof LanternBlock) && !(block.get() instanceof ChainBlock);
    }

    public static BakedModel wrapLocation(ModelResourceLocation location, BakedModel model) {
        return model != null && eligible(location) ? wrap(model) : model;
    }

    public static BakedModel wrap(@Nullable BakedModel model) {
        if (model == null || model instanceof FoliageModel) return model;
        String name = model.getClass().getName();
        if (name.startsWith(CONNECTED_TEXTURES)) return model;
        if (name.startsWith(CONTINUITY)) return wrapContinuity(model);
        if (name.startsWith(SNOW_REAL_MAGIC) || name.equals(EMISSIVE_WRAPPER)) {
            wrapFields(model);
            return model;
        }
        if (!vanillaAdapter(model)) return model;
        return new FoliageModel(model);
    }

    private static BakedModel wrapContinuity(BakedModel outer) {
        BakedModel holder = outer;
        int depth = 0;
        while (depth++ < 16) {
            Optional<Field> field = WRAPPED_FIELD.get(holder.getClass());
            if (field.isEmpty()) break;
            try {
                BakedModel inner = (BakedModel) field.get().get(holder);
                if (inner == null) break;
                if (inner.getClass().getName().startsWith(CONTINUITY)) {
                    holder = inner;
                    continue;
                }
                BakedModel wrapped = wrap(inner);
                if (wrapped != inner) field.get().set(holder, wrapped);
                return outer;
            } catch (ReflectiveOperationException | RuntimeException exception) {
                warn(outer.getClass().getName(), exception);
                return outer;
            }
        }
        warn(outer.getClass().getName(), null);
        return outer;
    }

    private static void wrapFields(Object model) {
        for (Field field : MODEL_FIELDS.get(model.getClass())) {
            try {
                BakedModel inner = (BakedModel) field.get(model);
                BakedModel wrapped = wrap(inner);
                if (wrapped != inner) field.set(model, wrapped);
            } catch (ReflectiveOperationException | RuntimeException exception) {
                warn(model.getClass().getName() + "." + field.getName(), exception);
            }
        }
    }

    private static boolean vanillaAdapter(BakedModel model) {
        Optional<Method> method = ADAPTER_METHOD.get(model.getClass());
        if (method.isEmpty()) return true;
        try {
            return (boolean) method.get().invoke(model);
        } catch (ReflectiveOperationException | RuntimeException exception) {
            return true;
        }
    }

    private static void warn(String what, @Nullable Throwable exception) {
        if (!WARNED.add(what)) return;
        if (exception == null) SpicedCider.LOGGER.warn("Foliage wrapping could not reach the model inside {}", what);
        else SpicedCider.LOGGER.warn("Foliage wrapping could not reach the model inside {}: {}", what, exception.toString());
    }
}

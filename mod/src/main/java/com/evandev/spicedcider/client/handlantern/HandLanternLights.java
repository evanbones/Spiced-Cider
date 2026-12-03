package com.evandev.spicedcider.client.handlantern;

import com.evandev.spicedcider.content.item.HandLanternItem;
import dev.lambdaurora.lambdynlights.api.DynamicLightsContext;
import dev.lambdaurora.lambdynlights.api.behavior.DynamicLightBehaviorManager;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;

final class HandLanternLights {
    private static final Map<LivingEntity, HandLanternLight> LIGHTS = new IdentityHashMap<>();
    private static DynamicLightBehaviorManager manager;

    private static DynamicLightBehaviorManager manager() {
        if (manager == null) {
            try {
                Object instance = Class.forName("dev.lambdaurora.lambdynlights.LambDynLights").getMethod("get").invoke(null);
                manager = ((DynamicLightsContext) instance).dynamicLightBehaviorManager();
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("LambDynamicLights is missing its behavior manager", e);
            }
        }
        return manager;
    }

    static void tick(ClientLevel level) {
        DynamicLightBehaviorManager manager = manager();
        for (Entity entity : level.entitiesForRendering()) {
            if (entity instanceof LivingEntity living && !LIGHTS.containsKey(living) && HandLanternItem.holdsLit(living)) {
                HandLanternLight light = new HandLanternLight(living);
                LIGHTS.put(living, light);
                manager.add(light);
            }
        }
        Iterator<HandLanternLight> lights = LIGHTS.values().iterator();
        while (lights.hasNext()) {
            HandLanternLight light = lights.next();
            LivingEntity entity = light.entity();
            if (entity.isRemoved() || entity.level() != level || !HandLanternItem.holdsLit(entity)) {
                manager.remove(light);
                lights.remove();
            }
        }
    }

    static void clear() {
        if (LIGHTS.isEmpty()) return;
        DynamicLightBehaviorManager manager = manager();
        LIGHTS.values().forEach(manager::remove);
        LIGHTS.clear();
    }
}

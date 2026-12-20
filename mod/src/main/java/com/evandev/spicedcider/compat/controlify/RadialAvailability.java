package com.evandev.spicedcider.compat.controlify;

import com.evandev.spicedcider.SpicedCider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.lang.reflect.Method;

public final class RadialAvailability {
    private static final String KEY_NAMESPACE = "fabric-key-binding-api-v1";
    private static final Method CAN_OPEN_GUIDE = find("com.evandev.fieldguide.client.FieldGuideClient", "canOpenGuide");
    private static final Method ACTIVE_ATLAS = find("pepjebs.mapatlases.client.MapAtlasesClient", "getCurrentActiveAtlas");

    public static boolean available(ResourceLocation binding) {
        if (!KEY_NAMESPACE.equals(binding.getNamespace())) return true;
        try {
            return switch (binding.getPath()) {
                case "key.fieldguide.open" -> CAN_OPEN_GUIDE == null || (Boolean) CAN_OPEN_GUIDE.invoke(null);
                case "key.map_atlases.open_minimap" -> ACTIVE_ATLAS == null || !((ItemStack) ACTIVE_ATLAS.invoke(null)).isEmpty();
                default -> true;
            };
        } catch (ReflectiveOperationException | RuntimeException e) {
            return true;
        }
    }

    private static Method find(String owner, String name) {
        try {
            return Class.forName(owner).getMethod(name);
        } catch (ReflectiveOperationException | LinkageError e) {
            SpicedCider.LOGGER.warn("Radial menu can't check {}.{}: {}", owner, name, e.toString());
            return null;
        }
    }
}

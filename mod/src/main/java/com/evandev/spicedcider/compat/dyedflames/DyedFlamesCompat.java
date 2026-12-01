package com.evandev.spicedcider.compat.dyedflames;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.neoforged.fml.ModList;

import java.lang.reflect.Method;

public class DyedFlamesCompat {
    private static boolean resolved;
    private static Object fireSourceType;
    private static Method setMethod;

    public static void setFireSource(Entity entity, Block fire) {
        if (!resolve()) {
            return;
        }
        try {
            setMethod.invoke(fireSourceType, entity, fire);
        } catch (ReflectiveOperationException ignored) {
        }
    }

    private static synchronized boolean resolve() {
        if (!resolved) {
            resolved = true;
            if (ModList.get().isLoaded("dyedflames")) {
                try {
                    Object type = Class.forName("fuzs.dyedflames.init.ModRegistry")
                            .getField("LAST_FIRE_SOURCE_ATTACHMENT_TYPE").get(null);
                    Method set = Class.forName("fuzs.puzzleslib.api.attachment.v4.DataAttachmentType")
                            .getMethod("set", Object.class, Object.class);
                    fireSourceType = type;
                    setMethod = set;
                } catch (ReflectiveOperationException | LinkageError ignored) {
                }
            }
        }
        return setMethod != null;
    }
}

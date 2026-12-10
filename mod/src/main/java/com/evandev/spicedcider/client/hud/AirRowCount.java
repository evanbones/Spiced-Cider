package com.evandev.spicedcider.client.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.fml.ModList;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

public class AirRowCount {
    private static MethodHandle draw;
    private static boolean resolved;

    public static void draw(GuiGraphics graphics, int x, int y, int bubbles, boolean left, Minecraft minecraft) {
        if (bubbles <= 10) return;
        MethodHandle handle = handle();
        if (handle == null) return;
        try {
            handle.invokeExact(graphics, x, y, bubbles, left, 10, minecraft.font);
        } catch (Throwable e) {
            draw = null;
        }
    }

    private static MethodHandle handle() {
        if (!resolved) {
            resolved = true;
            if (ModList.get().isLoaded("overflowingbars")) {
                try {
                    Class<?> renderer = Class.forName("fuzs.overflowingbars.client.gui.RowCountRenderer");
                    draw = MethodHandles.publicLookup().findStatic(renderer, "drawBarRowCount",
                            MethodType.methodType(void.class, GuiGraphics.class, int.class, int.class, int.class, boolean.class, int.class, Font.class));
                } catch (ReflectiveOperationException ignored) {
                }
            }
        }
        return draw;
    }
}

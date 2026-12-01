package com.evandev.spicedcider.content.dyeing;

import net.mehvahdjukaar.moonlight.api.set.BlocksColorAPI;
import net.mehvahdjukaar.moonlight.api.util.math.colors.LABColor;
import net.mehvahdjukaar.moonlight.api.util.math.colors.RGBColor;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

public class DyeMixing {
    public static int mix(int oldColor, int newColor, int oldAmount, int newAmount) {
        return new RGBColor(oldColor).asHCL().mixWith(new RGBColor(newColor).asHCL(), (float) newAmount / (oldAmount + newAmount)).asRGB().toInt() | 0xFF000000;
    }

    public static DyeColor closest(int color) {
        LABColor lab = new RGBColor(color).asLAB();
        double best = Double.MAX_VALUE;
        DyeColor closest = DyeColor.WHITE;
        for (DyeColor dye : DyeColor.values()) {
            double dist = new RGBColor(dye.getTextureDiffuseColor()).asLAB().distTo(lab);
            if (dist < best) {
                best = dist;
                closest = dye;
            }
        }
        return closest;
    }

    @Nullable
    public static Item recolored(Item item, DyeColor color) {
        return BlocksColorAPI.changeColor(item, color);
    }

    @Nullable
    public static String family(Item item) {
        return BlocksColorAPI.getKey(item);
    }

    @Nullable
    public static Item colored(String family, DyeColor color) {
        return BlocksColorAPI.getColoredItem(family, color);
    }
}

package com.evandev.spicedcider.compat.tide;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;

import java.util.List;
import java.util.Locale;
import java.util.Map;

public class FishingLineColors {
    private static final List<Integer> RAINBOW = List.of(0xE40303, 0xFF8C00, 0xFFED00, 0x008026, 0x004CFF, 0x732982);
    private static final List<Integer> BISEXUAL = List.of(0xD60270, 0xD60270, 0x9B4F96, 0x0038A8, 0x0038A8);
    private static final List<Integer> LESBIAN = List.of(0xD52D00, 0xEF7627, 0xFF9A56, 0xFFFFFF, 0xD162A4, 0xB55690, 0xA30262);
    private static final List<Integer> AROMANTIC = List.of(0x3DA542, 0xA7D379, 0xFFFFFF, 0xA9A9A9, 0x000000);
    private static final List<Integer> PANSEXUAL = List.of(0xFF218C, 0xFFD800, 0x21B1FF);
    private static final List<Integer> TRANSGENDER = List.of(0x5BCEFA, 0xF5A9B8, 0xFFFFFF, 0xF5A9B8, 0x5BCEFA);
    private static final List<Integer> NON_BINARY = List.of(0xFCF434, 0xFFFFFF, 0x9C59D1, 0x2C2C2C);
    private static final List<Integer> GENDERFLUID = List.of(0xFF76A4, 0xFFFFFF, 0xC011D7, 0x000000, 0x2F3CBE);
    private static final Map<String, List<Integer>> FLAGS = Map.ofEntries(
            Map.entry("pride", RAINBOW),
            Map.entry("gay", RAINBOW),
            Map.entry("bi", BISEXUAL),
            Map.entry("bisexual", BISEXUAL),
            Map.entry("lesbian", LESBIAN),
            Map.entry("aro", AROMANTIC),
            Map.entry("aromantic", AROMANTIC),
            Map.entry("pan", PANSEXUAL),
            Map.entry("pansexual", PANSEXUAL),
            Map.entry("trans", TRANSGENDER),
            Map.entry("transgender", TRANSGENDER),
            Map.entry("non-binary", NON_BINARY),
            Map.entry("nonbinary", NON_BINARY),
            Map.entry("enby", NON_BINARY),
            Map.entry("genderfluid", GENDERFLUID));

    public static String color(ItemStack line, int segment, String original) {
        if (line.has(DataComponents.CUSTOM_NAME)) {
            List<Integer> flag = FLAGS.get(line.getHoverName().getString().trim().toLowerCase(Locale.ROOT));
            if (flag != null) return hex(flag.get(Math.floorMod(segment, flag.size())));
        }
        DyedItemColor dyed = line.get(DataComponents.DYED_COLOR);
        return dyed == null ? original : hex(dyed.rgb());
    }

    private static String hex(int rgb) {
        return String.format(Locale.ROOT, "#%06X", rgb & 0xFFFFFF);
    }
}

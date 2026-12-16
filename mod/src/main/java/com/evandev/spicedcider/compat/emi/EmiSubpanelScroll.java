package com.evandev.spicedcider.compat.emi;

import dev.emi.emi.config.SidebarType;
import dev.emi.emi.runtime.EmiSidebars;
import dev.emi.emi.screen.EmiScreenManager;

import java.util.EnumMap;
import java.util.Map;

public class EmiSubpanelScroll {
    private static final Map<SidebarType, Integer> ROWS = new EnumMap<>(SidebarType.class);

    public interface Subpanel {
        void spicedcider$markSubpanel();

        boolean spicedcider$isSubpanel();
    }

    public static int offset(EmiScreenManager.ScreenSpace space) {
        if (!(space instanceof Subpanel subpanel) || !subpanel.spicedcider$isSubpanel()) return 0;
        return rows(space.getType(), space.tw, space.th) * space.tw;
    }

    public static int rows(SidebarType type, int width, int height) {
        int max = maxRows(type, width, height);
        int rows = Math.min(ROWS.getOrDefault(type, 0), max);
        return Math.max(rows, 0);
    }

    public static boolean scroll(SidebarType type, int width, int height, int delta) {
        int max = maxRows(type, width, height);
        if (max <= 0) return false;
        int rows = Math.max(0, Math.min(rows(type, width, height) + delta, max));
        ROWS.put(type, rows);
        return true;
    }

    private static int maxRows(SidebarType type, int width, int height) {
        if (width <= 0) return 0;
        int total = EmiSidebars.getStacks(type).size();
        return (total + width - 1) / width - height;
    }
}

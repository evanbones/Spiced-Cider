package com.evandev.spicedcider.client.panning;

import com.evandev.spicedcider.content.item.PanItem;
import com.evandev.spicedcider.util.CarriedItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

public final class PanningSpotVisibility {
    private static long checkedTick = Long.MIN_VALUE;
    private static boolean visible;

    public static boolean visible() {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.level == null) return false;
        long tick = minecraft.level.getGameTime();
        if (tick != checkedTick) {
            checkedTick = tick;
            visible = CarriedItems.has(player, stack -> stack.getItem() instanceof PanItem);
        }
        return visible;
    }
}

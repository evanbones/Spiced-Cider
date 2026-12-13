package com.evandev.spicedcider.client.inventory;

import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import pepjebs.mapatlases.client.MapAtlasesClient;
import pepjebs.mapatlases.item.MapAtlasItem;

public class AtlasTabOpener {

    public static boolean hasMaps(ItemStack atlas) {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.level != null && !MapAtlasItem.getMaps(atlas, minecraft.level).isEmpty();
    }

    public static void open(ItemStack atlas) {
        MapAtlasesClient.openScreen(atlas, null, false);
    }
}

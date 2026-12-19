package com.evandev.spicedcider.compat.vanillabackport;

import com.evandev.spicedcider.client.gravestone.ClientGraves;
import com.evandev.spicedcider.client.toolbox.ClientToolboxes;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import net.neoforged.fml.ModList;

public class GraveWaypointProvider {
    private static boolean registered;

    public static void register() {
        if (registered) return;
        registered = true;
        PositionWaypointProvider.register(new PositionWaypointProvider("grave", SpicedCiderConfig.CLIENT.graveLocatorBar::get, ClientGraves::positions));
        if (ModList.get().isLoaded("create")) {
            PositionWaypointProvider.register(new PositionWaypointProvider("toolbox", SpicedCiderConfig.CLIENT.toolboxLocatorBar::get, ClientToolboxes::positions));
        }
    }
}

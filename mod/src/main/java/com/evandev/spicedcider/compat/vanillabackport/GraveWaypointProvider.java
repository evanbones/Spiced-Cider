package com.evandev.spicedcider.compat.vanillabackport;

import com.evandev.spicedcider.client.gravestone.ClientGraves;
import com.evandev.spicedcider.client.locator.LodestoneCompasses;
import com.evandev.spicedcider.client.pets.ClientPets;
import com.evandev.spicedcider.client.toolbox.ClientToolboxes;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import net.neoforged.fml.ModList;

public class GraveWaypointProvider {
    private static boolean registered;

    public static void register() {
        if (registered) return;
        registered = true;
        PositionWaypointProvider.register(new PositionWaypointProvider("grave", SpicedCiderConfig.CLIENT.graveLocatorBar::get, ClientGraves::positions));
        PositionWaypointProvider.register(new PositionWaypointProvider("lodestone", SpicedCiderConfig.CLIENT.lodestoneLocatorBar::get, LodestoneCompasses::positions));
        if (ModList.get().isLoaded("redomesticate")) {
            PositionWaypointProvider.register(new PositionWaypointProvider("pet", SpicedCiderConfig.CLIENT.petLocatorBar::get, ClientPets::positions));
        }
        if (ModList.get().isLoaded("create")) {
            PositionWaypointProvider.register(new PositionWaypointProvider("toolbox", SpicedCiderConfig.CLIENT.toolboxLocatorBar::get, ClientToolboxes::positions));
        }
    }
}

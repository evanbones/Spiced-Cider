package com.evandev.spicedcider.client.toolbox;

import net.minecraft.core.GlobalPos;

import java.util.Collection;
import java.util.List;

public class ClientToolboxes {
    private static List<GlobalPos> positions = List.of();

    public static void receive(List<GlobalPos> received) {
        positions = List.copyOf(received);
    }

    public static Collection<GlobalPos> positions() {
        return positions;
    }
}

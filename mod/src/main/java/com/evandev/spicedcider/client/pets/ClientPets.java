package com.evandev.spicedcider.client.pets;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.Entity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ClientPets {
    private static Map<UUID, GlobalPos> positions = Map.of();

    public static void receive(Map<UUID, GlobalPos> received) {
        positions = Map.copyOf(received);
    }

    public static Map<String, GlobalPos> positions(LocalPlayer player) {
        Map<String, GlobalPos> keyed = new HashMap<>();
        if (positions.isEmpty()) return keyed;
        positions.forEach((id, pos) -> keyed.put(id.toString(), pos));
        for (Entity entity : player.clientLevel.entitiesForRendering()) {
            if (entity.isAlive() && positions.containsKey(entity.getUUID())) {
                keyed.put(entity.getUUID().toString(), GlobalPos.of(player.level().dimension(), entity.blockPosition()));
            }
        }
        return keyed;
    }
}

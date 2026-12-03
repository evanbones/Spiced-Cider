package com.evandev.spicedcider.compat.create.rollerdoor;

import com.evandev.spicedcider.networking.RollerDoorPayload;
import net.minecraft.core.BlockPos;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class RollerDoorClientState {
    private static final Map<Key, RollerDoorPayload> STATES = new ConcurrentHashMap<>();

    public static void receive(RollerDoorPayload payload) {
        if (STATES.size() > 4096) STATES.clear();
        STATES.put(new Key(payload.entityId(), payload.localPos().asLong()), payload);
    }

    static RollerDoorPayload get(int entityId, BlockPos localPos) {
        return STATES.get(new Key(entityId, localPos.asLong()));
    }

    private record Key(int entityId, long pos) {
    }
}

package com.evandev.spicedcider.compat.beams;

import com.syl.beams.blockentities.BeamBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public class BeamMaterials {
    private static final Map<String, Supplier<BlockState>> REFERENCES = new ConcurrentHashMap<>();

    public static void register(String woodType, Supplier<BlockState> reference) {
        REFERENCES.put(woodType, reference);
    }

    public static BlockState reference(BeamBlockEntity.BeamLink link) {
        if (link == null || link.woodType == null) return null;
        Supplier<BlockState> reference = REFERENCES.get(link.woodType);
        return reference == null ? null : reference.get();
    }
}

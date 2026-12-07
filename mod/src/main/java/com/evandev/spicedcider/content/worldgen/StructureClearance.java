package com.evandev.spicedcider.content.worldgen;

import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;

import java.util.Map;

public class StructureClearance {
    public static boolean intersectsStructure(WorldGenLevel level, BoundingBox box) {
        for (int cx = box.minX() >> 4; cx <= box.maxX() >> 4; cx++) {
            for (int cz = box.minZ() >> 4; cz <= box.maxZ() >> 4; cz++) {
                if (!level.hasChunk(cx, cz)) continue;
                ChunkAccess chunk = level.getChunk(cx, cz, ChunkStatus.STRUCTURE_REFERENCES);
                for (Map.Entry<Structure, LongSet> entry : chunk.getAllReferences().entrySet()) {
                    for (long ref : entry.getValue()) {
                        int sx = ChunkPos.getX(ref);
                        int sz = ChunkPos.getZ(ref);
                        if (!level.hasChunk(sx, sz)) continue;
                        StructureStart start = level.getChunk(sx, sz, ChunkStatus.STRUCTURE_STARTS).getStartForStructure(entry.getKey());
                        if (start == null || !start.isValid() || !start.getBoundingBox().intersects(box)) continue;
                        for (StructurePiece piece : start.getPieces()) {
                            if (piece.getBoundingBox().intersects(box)) return true;
                        }
                    }
                }
            }
        }
        return false;
    }
}

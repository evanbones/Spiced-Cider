package com.evandev.spicedcider.lodgen;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.LongSets;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class LodLedger extends SavedData {
    public static final String DATA_NAME = "spicedcider_voxy_lod_synced";
    public static final SavedData.Factory<LodLedger> FACTORY = new SavedData.Factory<>(LodLedger::new, LodLedger::load, null);

    private final Map<UUID, LongSet> players = new ConcurrentHashMap<>();
    private final Map<UUID, LongSet> previews = new ConcurrentHashMap<>();

    public static LodLedger get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(FACTORY, DATA_NAME);
    }

    public LongSet chunks(UUID player) {
        return players.computeIfAbsent(player, uuid -> LongSets.synchronize(new LongOpenHashSet()));
    }

    public LongSet previewed(UUID player) {
        return previews.computeIfAbsent(player, uuid -> LongSets.synchronize(new LongOpenHashSet()));
    }

    public void remove(UUID key) {
        boolean removed = players.remove(key) != null;
        if (previews.remove(key) != null || removed) setDirty();
    }

    public void clear(UUID player) {
        LongSet chunks = players.get(player);
        if (chunks != null) chunks.clear();
        chunks = previews.get(player);
        if (chunks != null) chunks.clear();
        setDirty();
    }

    @Override
    public boolean isDirty() {
        return super.isDirty() || !players.isEmpty() || !previews.isEmpty();
    }

    @Override
    public @NotNull CompoundTag save(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        tag.put("players", write(players));
        tag.put("previews", write(previews));
        return tag;
    }

    private static CompoundTag write(Map<UUID, LongSet> sets) {
        CompoundTag list = new CompoundTag();
        sets.forEach((uuid, chunks) -> {
            long[] array;
            synchronized (chunks) {
                array = chunks.toLongArray();
            }
            list.put(uuid.toString(), new LongArrayTag(array));
        });
        return list;
    }

    public static LodLedger load(CompoundTag tag, HolderLookup.Provider registries) {
        LodLedger data = new LodLedger();
        read(tag.getCompound("players"), data.players);
        read(tag.getCompound("previews"), data.previews);
        return data;
    }

    private static void read(CompoundTag list, Map<UUID, LongSet> sets) {
        for (String key : list.getAllKeys()) {
            if (list.getTagType(key) != Tag.TAG_LONG_ARRAY) continue;
            try {
                sets.put(UUID.fromString(key), LongSets.synchronize(new LongOpenHashSet(list.getLongArray(key))));
            } catch (IllegalArgumentException ignored) {
            }
        }
    }
}

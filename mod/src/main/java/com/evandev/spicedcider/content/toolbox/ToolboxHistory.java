package com.evandev.spicedcider.content.toolbox;

import com.evandev.spicedcider.networking.ToolboxPositionsPayload;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;

public class ToolboxHistory extends SavedData {
    private static final String NAME = "spicedcider_toolboxes";

    private final Map<UUID, List<GlobalPos>> toolboxes = new HashMap<>();
    private MinecraftServer server;

    public static ToolboxHistory get(MinecraftServer server) {
        ToolboxHistory history = server.overworld().getDataStorage().computeIfAbsent(new Factory<>(ToolboxHistory::new, ToolboxHistory::load, null), NAME);
        history.server = server;
        return history;
    }

    private static ToolboxHistory load(CompoundTag tag, HolderLookup.Provider registries) {
        ToolboxHistory history = new ToolboxHistory();
        for (String key : tag.getAllKeys()) {
            try {
                List<GlobalPos> positions = new ArrayList<>(GlobalPos.CODEC.listOf().parse(NbtOps.INSTANCE, tag.get(key)).result().orElse(List.of()));
                if (!positions.isEmpty()) history.toolboxes.put(UUID.fromString(key), positions);
            } catch (IllegalArgumentException ignored) {
            }
        }
        return history;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        this.toolboxes.forEach((id, positions) -> {
            Tag encoded = GlobalPos.CODEC.listOf().encodeStart(NbtOps.INSTANCE, positions).result().orElse(null);
            if (encoded != null) tag.put(id.toString(), encoded);
        });
        return tag;
    }

    public void sync(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new ToolboxPositionsPayload(List.copyOf(this.toolboxes.getOrDefault(player.getUUID(), List.of()))));
    }

    private void sync(UUID owner) {
        if (this.server == null) return;
        ServerPlayer player = this.server.getPlayerList().getPlayer(owner);
        if (player != null) sync(player);
    }

    public void add(UUID owner, GlobalPos pos) {
        this.toolboxes.values().forEach(positions -> positions.remove(pos));
        this.toolboxes.computeIfAbsent(owner, id -> new ArrayList<>()).add(pos);
        setDirty();
        sync(owner);
    }

    public void remove(GlobalPos pos) {
        this.toolboxes.forEach((owner, positions) -> {
            if (positions.remove(pos)) sync(owner);
        });
        this.toolboxes.values().removeIf(List::isEmpty);
        setDirty();
    }

    public void prune(UUID owner, Predicate<GlobalPos> gone) {
        List<GlobalPos> positions = this.toolboxes.get(owner);
        if (positions == null || !positions.removeIf(gone)) return;
        if (positions.isEmpty()) this.toolboxes.remove(owner);
        setDirty();
        sync(owner);
    }
}

package com.evandev.spicedcider.entities.pathfinder;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.networking.PathfinderQuillsPayload;
import com.evandev.spicedcider.networking.PathfinderQuillsPayload.Quill;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class PathfinderQuillSync {
    private static final List<ResourceKey<Level>> DIMENSIONS = List.of(Level.OVERWORLD, Level.NETHER);
    private static List<Quill> received = List.of();

    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        if (!ModList.get().isLoaded("supplementaries") || !ModList.get().isLoaded("quark")) return;
        PathfinderQuillsPayload payload = new PathfinderQuillsPayload(build(event.getPlayerList().getServer()));
        event.getRelevantPlayers().forEach(player -> PacketDistributor.sendToPlayer(player, payload));
    }

    private static List<Quill> build(MinecraftServer server) {
        List<Quill> structures = new ArrayList<>();
        List<Quill> biomes = new ArrayList<>();
        for (ResourceKey<Level> dimension : DIMENSIONS) {
            ServerLevel level = server.getLevel(dimension);
            if (level == null) continue;
            PathfinderQuills.families(level).forEach(family -> addNew(structures, new Quill(PathfinderQuills.structure(family), family.memberIds())));
            PathfinderQuills.biomes(level).forEach(biome -> addNew(biomes, new Quill(PathfinderQuills.biome(biome), List.of())));
        }
        structures.addAll(biomes);
        return structures;
    }

    private static void addNew(List<Quill> list, Quill quill) {
        if (list.stream().noneMatch(other -> ItemStack.isSameItemSameComponents(other.stack(), quill.stack()))) list.add(quill);
    }

    public static void receive(PathfinderQuillsPayload payload) {
        received = payload.quills();
    }

    public static void clearReceived() {
        received = List.of();
    }

    public static List<Quill> received() {
        return received;
    }
}

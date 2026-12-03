package com.evandev.spicedcider.client.resource;

import com.evandev.spicedcider.mixin.minecraft.client.PackAccessor;
import com.google.common.collect.ImmutableList;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.server.packs.repository.Pack;
import net.neoforged.fml.loading.FMLPaths;

import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class PinnedPackOrder {
    private static final Path RPO_CONFIG = FMLPaths.CONFIGDIR.get().resolve("resourcepackoverrides.json");

    public static List<Pack> apply(List<Pack> selected) {
        List<Pack> pinned = new ArrayList<>();
        for (Pack pack : selected) {
            if (isPinned(pack)) {
                pinned.add(pack);
            }
        }
        if (pinned.isEmpty()) {
            return selected;
        }

        List<String> order = readConfiguredOrder();
        pinned.sort(Comparator.comparingInt(pack -> order.indexOf(pack.getId())));

        List<Pack> rest = new ArrayList<>(selected);
        List<Pack> block = new ArrayList<>();
        for (Pack pack : pinned) {
            block.add(pack);
            for (Pack child : pack.getChildren()) {
                if (rest.contains(child) && !block.contains(child)) {
                    block.add(child);
                }
            }
        }
        rest.removeAll(block);

        rest.addAll(bottomAnchor(rest), block);
        return ImmutableList.copyOf(rest);
    }

    private static boolean isPinned(Pack pack) {
        boolean hidden = pack.isHidden() || ((PackAccessor) pack).spicedcider$metadata().isHidden();
        return hidden && pack.getDefaultPosition() == Pack.Position.TOP;
    }

    private static int bottomAnchor(List<Pack> packs) {
        Set<Pack> bottomChildren = new HashSet<>();
        int index = 0;
        while (index < packs.size()) {
            Pack pack = packs.get(index);
            boolean fixedBottom = pack.isFixedPosition() && pack.getDefaultPosition() == Pack.Position.BOTTOM;
            if (!fixedBottom && !bottomChildren.contains(pack)) {
                break;
            }
            if (fixedBottom) {
                bottomChildren.addAll(pack.getChildren());
            }
            index++;
        }
        return index;
    }

    private static List<String> readConfiguredOrder() {
        if (!Files.isRegularFile(RPO_CONFIG)) {
            return List.of();
        }
        try (Reader reader = Files.newBufferedReader(RPO_CONFIG)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            JsonArray packs = root.getAsJsonArray("default_packs");
            if (packs == null) {
                return List.of();
            }
            List<String> ids = new ArrayList<>();
            for (JsonElement element : packs) {
                ids.add(element.getAsString());
            }
            return ids;
        } catch (Exception e) {
            return List.of();
        }
    }
}

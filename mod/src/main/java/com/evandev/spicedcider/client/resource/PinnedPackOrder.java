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
        List<String> order = readConfiguredOrder();
        List<Pack> bottom = bottomBlock(selected, order);

        Set<Pack> children = new HashSet<>();
        for (Pack pack : selected) {
            children.addAll(pack.getChildren());
        }

        List<Pack> pinned = new ArrayList<>();
        for (Pack pack : selected) {
            if (isPinned(pack) && !bottom.contains(pack) && !children.contains(pack)) {
                pinned.add(pack);
            }
        }
        pinned.sort(Comparator.comparingInt(pack -> order.indexOf(pack.getId())));

        List<Pack> block = new ArrayList<>();
        for (Pack pack : pinned) {
            block.add(pack);
            for (Pack child : pack.getChildren()) {
                if (selected.contains(child) && !block.contains(child) && !bottom.contains(child)) {
                    block.add(child);
                }
            }
        }

        List<Pack> rest = new ArrayList<>(selected);
        rest.removeAll(bottom);
        rest.removeAll(block);

        List<Pack> result = new ArrayList<>(bottom);
        result.addAll(block);
        result.addAll(rest);
        return ImmutableList.copyOf(result);
    }

    private static List<Pack> bottomBlock(List<Pack> selected, List<String> order) {
        List<Pack> children = new ArrayList<>();
        for (Pack pack : selected) {
            children.addAll(pack.getChildren());
        }
        List<Pack> fixedBottom = new ArrayList<>();
        for (Pack pack : selected) {
            if (pack.isFixedPosition() && pack.getDefaultPosition() == Pack.Position.BOTTOM && !children.contains(pack)) {
                fixedBottom.add(pack);
            }
        }
        fixedBottom.sort(Comparator.comparingInt(pack -> {
            int index = order.indexOf(pack.getId());
            return index < 0 ? Integer.MAX_VALUE : index;
        }));

        List<Pack> block = new ArrayList<>();
        for (Pack pack : fixedBottom) {
            block.add(pack);
            for (Pack child : pack.getChildren()) {
                if (selected.contains(child) && !block.contains(child)) {
                    block.add(child);
                }
            }
        }
        return block;
    }

    private static boolean isPinned(Pack pack) {
        boolean hidden = pack.isHidden() || ((PackAccessor) pack).spicedcider$metadata().isHidden();
        return hidden && pack.getDefaultPosition() == Pack.Position.TOP;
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

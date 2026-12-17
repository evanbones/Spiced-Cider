package com.evandev.spicedcider.resource;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.SharedConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.AbstractPackResources;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.IoSupplier;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import org.jetbrains.annotations.Nullable;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class MemoryPack extends AbstractPackResources {
    private final PackType type;
    private final Map<ResourceLocation, byte[]> files = new LinkedHashMap<>();
    private final byte[] meta;

    public MemoryPack(String id, PackType type) {
        super(new PackLocationInfo(id, Component.literal(id), PackSource.BUILT_IN, Optional.empty()));
        this.type = type;
        JsonObject pack = new JsonObject();
        pack.addProperty("description", id);
        pack.addProperty("pack_format", SharedConstants.getCurrentVersion().getPackVersion(type));
        JsonObject root = new JsonObject();
        root.add("pack", pack);
        meta = root.toString().getBytes(StandardCharsets.UTF_8);
    }

    public void add(ResourceLocation path, JsonElement json) {
        files.put(path, json.toString().getBytes(StandardCharsets.UTF_8));
    }

    public void addToRepository(AddPackFindersEvent event) {
        PackResources self = this;
        Pack.ResourcesSupplier supplier = new Pack.ResourcesSupplier() {
            @Override
            public PackResources openPrimary(PackLocationInfo info) {
                return self;
            }

            @Override
            public PackResources openFull(PackLocationInfo info, Pack.Metadata metadata) {
                return self;
            }
        };
        Pack pack = Pack.readMetaAndCreate(location(), supplier, type, new PackSelectionConfig(true, Pack.Position.BOTTOM, true));
        if (pack != null) event.addRepositorySource(consumer -> consumer.accept(pack.hidden()));
    }

    private static IoSupplier<InputStream> open(byte[] bytes) {
        return () -> new ByteArrayInputStream(bytes);
    }

    @Override
    public @Nullable IoSupplier<InputStream> getRootResource(String... elements) {
        return elements.length == 1 && elements[0].equals("pack.mcmeta") ? open(meta) : null;
    }

    @Override
    public @Nullable IoSupplier<InputStream> getResource(PackType packType, ResourceLocation location) {
        if (packType != type) return null;
        byte[] bytes = files.get(location);
        return bytes == null ? null : open(bytes);
    }

    @Override
    public void listResources(PackType packType, String namespace, String path, ResourceOutput output) {
        if (packType != type) return;
        String prefix = path.endsWith("/") ? path : path + "/";
        files.forEach((location, bytes) -> {
            if (location.getNamespace().equals(namespace) && location.getPath().startsWith(prefix)) output.accept(location, open(bytes));
        });
    }

    @Override
    public Set<String> getNamespaces(PackType packType) {
        Set<String> namespaces = new HashSet<>();
        if (packType == type) files.keySet().forEach(location -> namespaces.add(location.getNamespace()));
        return namespaces;
    }

    @Override
    public void close() {
    }
}

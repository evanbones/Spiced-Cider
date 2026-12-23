package com.evandev.spicedcider.content.pets;

import com.evandev.spicedcider.networking.PetPositionsPayload;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CollaredPets extends SavedData {
    private static final String NAME = "spicedcider_collared_pets";

    private final Map<UUID, Map<UUID, GlobalPos>> pets = new HashMap<>();
    private final Map<UUID, UUID> owners = new HashMap<>();
    private MinecraftServer server;

    public static CollaredPets get(MinecraftServer server) {
        CollaredPets pets = server.overworld().getDataStorage().computeIfAbsent(new Factory<>(CollaredPets::new, CollaredPets::load, null), NAME);
        pets.server = server;
        return pets;
    }

    public void sync(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new PetPositionsPayload(Map.copyOf(this.pets.getOrDefault(player.getUUID(), Map.of()))));
    }

    private void sync(UUID owner) {
        if (this.server == null) return;
        ServerPlayer player = this.server.getPlayerList().getPlayer(owner);
        if (player != null) sync(player);
    }

    public void update(UUID owner, UUID pet, GlobalPos pos) {
        UUID previous = this.owners.put(pet, owner);
        if (previous != null && !previous.equals(owner)) remove(previous, pet);
        GlobalPos old = this.pets.computeIfAbsent(owner, id -> new HashMap<>()).put(pet, pos);
        if (!pos.equals(old)) {
            setDirty();
            sync(owner);
        }
    }

    public void remove(UUID pet) {
        UUID owner = this.owners.remove(pet);
        if (owner != null) remove(owner, pet);
    }

    private void remove(UUID owner, UUID pet) {
        Map<UUID, GlobalPos> owned = this.pets.get(owner);
        if (owned != null && owned.remove(pet) != null) {
            if (owned.isEmpty()) this.pets.remove(owner);
            setDirty();
            sync(owner);
        }
    }

    public boolean tracks(UUID pet) {
        return this.owners.containsKey(pet);
    }

    private static CollaredPets load(CompoundTag tag, HolderLookup.Provider registries) {
        CollaredPets pets = new CollaredPets();
        for (String key : tag.getAllKeys()) {
            UUID owner;
            try {
                owner = UUID.fromString(key);
            } catch (IllegalArgumentException e) {
                continue;
            }
            CompoundTag owned = tag.getCompound(key);
            for (String petKey : owned.getAllKeys()) {
                UUID pet;
                try {
                    pet = UUID.fromString(petKey);
                } catch (IllegalArgumentException e) {
                    continue;
                }
                GlobalPos.CODEC.parse(NbtOps.INSTANCE, owned.get(petKey)).result().ifPresent(pos -> {
                    pets.pets.computeIfAbsent(owner, id -> new HashMap<>()).put(pet, pos);
                    pets.owners.put(pet, owner);
                });
            }
        }
        return pets;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        this.pets.forEach((owner, owned) -> {
            CompoundTag entry = new CompoundTag();
            owned.forEach((pet, pos) -> GlobalPos.CODEC.encodeStart(NbtOps.INSTANCE, pos).result().ifPresent(encoded -> entry.put(pet.toString(), encoded)));
            tag.put(owner.toString(), entry);
        });
        return tag;
    }
}

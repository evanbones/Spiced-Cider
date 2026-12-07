package com.evandev.spicedcider.entities.pathfinder;

import com.evandev.spicedcider.content.loot.DisabledStructures;
import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.registry.ModTags;
import net.mehvahdjukaar.supplementaries.integration.platform.QuarkCompatImpl;
import net.mehvahdjukaar.supplementaries.reg.ModComponents;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import org.violetmoon.quark.content.tools.item.PathfindersQuillItem;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PathfinderQuills {
    public static final TagKey<Structure> BOTTLE_EXTRAS = TagKey.create(Registries.STRUCTURE, ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "map_in_a_bottle_extras"));
    public static final TagKey<Structure> BOTTLE_COMMON = TagKey.create(Registries.STRUCTURE, ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "map_in_a_bottle_common"));
    private static final int BOTTLE_COMMON_WEIGHT = 3;
    private static final int SEARCH_RADIUS = 500;
    private static final int ZOOM = 2;
    private static final Comparator<Holder<?>> BY_ID = Comparator.comparing(holder -> holder.unwrapKey().orElseThrow().location().toString());

    public record Family(ResourceLocation id, boolean grouped, List<Holder<Structure>> members) {
        public Holder<Structure> representative() {
            return members.getFirst();
        }

        public List<ResourceLocation> memberIds() {
            return members.stream().map(holder -> holder.unwrapKey().orElseThrow().location()).toList();
        }
    }

    static List<Family> families(ServerLevel level) {
        Set<Holder<Biome>> possible = level.getChunkSource().getGenerator().getBiomeSource().possibleBiomes();
        Set<Holder<Structure>> seen = new HashSet<>();
        List<Family> families = new ArrayList<>();
        level.registryAccess().registryOrThrow(Registries.STRUCTURE_SET).holders().sorted(BY_ID).forEach(set -> {
            List<Holder<Structure>> grouped = new ArrayList<>();
            for (StructureSet.StructureSelectionEntry entry : set.value().structures()) {
                Holder<Structure> structure = entry.structure();
                if (!isListed(structure) || !seen.add(structure)) continue;
                if (structure.value().biomes().stream().noneMatch(possible::contains)) continue;
                if (structure.is(ModTags.Structures.PATHFINDER_STANDALONE)) {
                    families.add(new Family(structure.unwrapKey().orElseThrow().location(), false, List.of(structure)));
                } else {
                    grouped.add(structure);
                }
            }
            if (grouped.size() == 1) {
                families.add(new Family(grouped.getFirst().unwrapKey().orElseThrow().location(), false, grouped));
            } else if (!grouped.isEmpty()) {
                families.add(new Family(set.unwrapKey().orElseThrow().location(), true, grouped));
            }
        });
        families.sort(Comparator.comparing(family -> family.id().toString()));
        return families;
    }

    public static SimpleWeightedRandomList<ItemStack> bottleQuills(ServerLevel level) {
        SimpleWeightedRandomList.Builder<ItemStack> quills = SimpleWeightedRandomList.builder();
        Set<StructureSet> usedSets = new HashSet<>();
        addBottleExtras(level, BOTTLE_COMMON, BOTTLE_COMMON_WEIGHT, quills, usedSets);
        addBottleExtras(level, BOTTLE_EXTRAS, 1, quills, usedSets);
        families(level).forEach(family -> quills.add(structure(family), family.representative().is(BOTTLE_COMMON) ? BOTTLE_COMMON_WEIGHT : 1));
        return quills.build();
    }

    private static void addBottleExtras(ServerLevel level, TagKey<Structure> tag, int weight, SimpleWeightedRandomList.Builder<ItemStack> quills, Set<StructureSet> usedSets) {
        Set<Holder<Biome>> possible = level.getChunkSource().getGenerator().getBiomeSource().possibleBiomes();
        Registry<StructureSet> sets = level.registryAccess().registryOrThrow(Registries.STRUCTURE_SET);
        level.registryAccess().registryOrThrow(Registries.STRUCTURE).getTagOrEmpty(tag).forEach(structure -> {
            if (structure.unwrapKey().isEmpty() || DisabledStructures.isDisabled(structure) || !structure.is(PathfinderTrades.EXCLUDED_STRUCTURES)) return;
            if (structure.value().biomes().stream().noneMatch(possible::contains)) return;
            StructureSet set = sets.stream().filter(candidate -> candidate.structures().stream().anyMatch(entry -> entry.structure().equals(structure))).findFirst().orElse(null);
            if (set != null && !usedSets.add(set)) return;
            quills.add(structure(new Family(structure.unwrapKey().orElseThrow().location(), false, List.of(structure))), weight);
        });
    }

    public static HolderSet<Structure> searchTargets(ServerLevel level, HolderSet<Structure> original) {
        if (original.size() != 1) return original;
        Holder<Structure> target = original.get(0);
        if (target.is(ModTags.Structures.PATHFINDER_STANDALONE)) return original;
        Registry<StructureSet> sets = level.registryAccess().registryOrThrow(Registries.STRUCTURE_SET);
        for (StructureSet set : sets) {
            if (set.structures().stream().noneMatch(entry -> entry.structure().equals(target))) continue;
            List<Holder<Structure>> members = set.structures().stream()
                    .map(StructureSet.StructureSelectionEntry::structure)
                    .filter(structure -> structure.equals(target) || (!DisabledStructures.isDisabled(structure)
                            && !structure.is(ModTags.Structures.PATHFINDER_STANDALONE)))
                    .distinct()
                    .toList();
            return members.size() > 1 ? HolderSet.direct(members) : original;
        }
        return original;
    }

    private static boolean isListed(Holder<Structure> structure) {
        return structure.unwrapKey().isPresent()
                && !DisabledStructures.isDisabled(structure)
                && !structure.is(PathfinderTrades.EXCLUDED_STRUCTURES);
    }

    static List<Holder<Biome>> biomes(ServerLevel level) {
        return level.getChunkSource().getGenerator().getBiomeSource().possibleBiomes().stream()
                .filter(holder -> !holder.is(PathfinderTrades.EXCLUDED_BIOMES) && holder.unwrapKey().isPresent())
                .sorted(BY_ID)
                .toList();
    }

    static ItemStack structure(Family family) {
        ResourceLocation target = family.representative().unwrapKey().orElseThrow().location();
        String key = (family.grouped() ? "structure_family." : "structure.") + family.id().getNamespace() + "." + family.id().getPath().replace('/', '.');
        ItemStack stack = new ItemStack(QuarkCompatImpl.CARTOGRAPHERS_QUILL.get());
        stack.set(ModComponents.QUILL_STRUCTURE.get(), target);
        stack.set(ModComponents.QUILL_SEARCH_RADIUS.get(), SEARCH_RADIUS);
        stack.set(ModComponents.QUILL_SKIP_KNOWN.get(), true);
        stack.set(ModComponents.QUILL_ZOOM.get(), ZOOM);
        stack.set(ModComponents.QUILL_MAP_NAME.get(), key);
        stack.set(DataComponents.ITEM_NAME, Component.translatable("item.spicedcider.cartographers_quill.target",
                Component.translatableWithFallback(key, readable(family.id().getPath()))));
        return stack;
    }

    static ItemStack biome(Holder<Biome> biome) {
        String id = biome.unwrapKey().orElseThrow().location().toString();
        return PathfindersQuillItem.forBiome(id, 0xFF000000 | biome.value().getFoliageColor());
    }

    public static ResourceLocation structureTarget(ItemStack stack) {
        return stack.get(ModComponents.QUILL_STRUCTURE.get());
    }

    private static String readable(String path) {
        String last = path.substring(path.lastIndexOf('/') + 1);
        StringBuilder out = new StringBuilder();
        for (String word : last.split("_")) {
            if (word.isEmpty()) continue;
            if (!out.isEmpty()) out.append(' ');
            out.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return out.toString();
    }
}

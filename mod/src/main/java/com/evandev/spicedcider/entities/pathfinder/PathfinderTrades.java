package com.evandev.spicedcider.entities.pathfinder;

import com.evandev.spicedcider.SpicedCider;
import java.util.Random;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.neoforged.fml.ModList;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class PathfinderTrades {
    public static final TagKey<Item> WANTS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "pathfinder_wants"));
    public static final TagKey<Structure> EXCLUDED_STRUCTURES = TagKey.create(Registries.STRUCTURE, ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "pathfinder_excluded"));
    public static final TagKey<Biome> EXCLUDED_BIOMES = TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "pathfinder_excluded"));
    private static final int STRUCTURE_OFFERS = 3;
    private static final int BIOME_OFFERS = 2;
    private static final int MAX_USES = 2;

    static void fill(ServerLevel level, RandomSource random, MerchantOffers offers) {
        if (ModList.get().isLoaded("supplementaries")) {
            for (PathfinderQuills.Family family : pick(PathfinderQuills.families(level), STRUCTURE_OFFERS, random)) {
                offers.add(offer(random, PathfinderQuills.structure(family)));
            }
        }
        if (ModList.get().isLoaded("quark")) {
            for (Holder<Biome> biome : pick(PathfinderQuills.biomes(level), BIOME_OFFERS, random)) {
                offers.add(offer(random, PathfinderQuills.biome(biome)));
            }
        }
    }

    private static <T> List<T> pick(List<T> candidates, int count, RandomSource random) {
        List<T> shuffled = new ArrayList<>(candidates);
        Collections.shuffle(shuffled, new Random(random.nextLong()));
        return shuffled.subList(0, Math.min(count, shuffled.size()));
    }

    private static MerchantOffer offer(RandomSource random, ItemStack result) {
        Item wanted = BuiltInRegistries.ITEM.getTag(WANTS)
                .flatMap(tag -> tag.getRandomElement(random))
                .map(Holder::value)
                .orElse(Items.WHEAT_SEEDS);
        int max = Math.min(16, new ItemStack(wanted).getMaxStackSize());
        int count = max <= 1 ? 1 : Mth.nextInt(random, Math.max(1, max / 4), max);
        return new MerchantOffer(new ItemCost(wanted, count), Optional.empty(), result, MAX_USES, 5, 0.0F);
    }
}

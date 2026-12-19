package com.evandev.spicedcider.compat.emi;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.compat.reliableremover.ReliableRemoverCompat;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiWorldInteractionRecipe;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.Optional;

public class MossShearingEmiRecipes {
    private static final String AA = "abundant_atmosphere";
    private static final List<String> SHAPES = List.of("", "_stairs", "_slab", "_wall");
    private static final List<String> VANILLA_MOSSY = List.of("cobblestone", "stone_brick");
    private static final List<String> AA_MOSSY = List.of("stone", "mud_brick", "shuffled_brick");
    private static final List<String> AA_RUSTY = List.of("cobbled_deepslate", "polished_deepslate", "deepslate_brick", "deepslate_tile");

    public static void register(EmiRegistry registry) {
        EmiStack shears = EmiStack.of(Items.SHEARS);
        Optional<Item> moss = item(ResourceLocation.fromNamespaceAndPath(AA, "moss_clump"));
        Optional<Item> rust = item(ResourceLocation.fromNamespaceAndPath(AA, "rust_moss_clump"));
        if (moss.isEmpty() || rust.isEmpty()) return;
        for (String base : VANILLA_MOSSY) addFamily(registry, shears, moss.get(), ResourceLocation.DEFAULT_NAMESPACE, base);
        for (String base : AA_MOSSY) addFamily(registry, shears, moss.get(), AA, base);
        for (String base : AA_RUSTY) addFamily(registry, shears, rust.get(), AA, base);
        add(registry, shears, moss.get(), ResourceLocation.fromNamespaceAndPath(AA, "mossy_basalt"));
        add(registry, shears, rust.get(), ResourceLocation.fromNamespaceAndPath(AA, "mossy_deepslate"));
    }

    private static void addFamily(EmiRegistry registry, EmiStack shears, Item clump, String namespace, String base) {
        for (String shape : SHAPES) {
            String full = shape.isEmpty() ? (base.endsWith("_brick") || base.endsWith("_tile") ? base + "s" : base) : base + shape;
            add(registry, shears, clump, ResourceLocation.fromNamespaceAndPath(namespace, "mossy_" + full));
        }
    }

    private static void add(EmiRegistry registry, EmiStack shears, Item clump, ResourceLocation mossyId) {
        Optional<Item> mossy = item(mossyId);
        Optional<Item> clean = item(ResourceLocation.withDefaultNamespace(mossyId.getPath().substring("mossy_".length())));
        if (mossy.isEmpty() || clean.isEmpty()) return;
        registry.addRecipe(EmiWorldInteractionRecipe.builder()
                .id(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "/moss_shearing/" + mossyId.getNamespace() + "/" + mossyId.getPath()))
                .leftInput(EmiStack.of(mossy.get()))
                .rightInput(shears, true)
                .output(EmiStack.of(clean.get()))
                .output(EmiStack.of(clump))
                .build());
    }

    private static Optional<Item> item(ResourceLocation id) {
        return BuiltInRegistries.ITEM.getOptional(id).filter(item -> item != Items.AIR && !ReliableRemoverCompat.isHiddenFromViewers(item));
    }
}

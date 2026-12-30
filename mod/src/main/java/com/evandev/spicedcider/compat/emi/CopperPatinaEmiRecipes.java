package com.evandev.spicedcider.compat.emi;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.compat.reliableremover.ReliableRemoverCompat;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.registry.ModItems;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiWorldInteractionRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WeatheringCopper;

import java.util.Optional;

public class CopperPatinaEmiRecipes {
    public static void register(EmiRegistry registry) {
        if (!SpicedCiderConfig.feature("copperPatina")) return;
        EmiStack patina = EmiStack.of(ModItems.COPPER_PATINA.get());
        Optional<Block> stage = Optional.of(Blocks.COPPER_BLOCK);
        while (stage.isPresent()) {
            Block block = stage.get();
            stage = WeatheringCopper.getNext(block);
            stage.ifPresent(next -> add(registry, patina, block, next));
        }
    }

    private static void add(EmiRegistry registry, EmiStack patina, Block block, Block next) {
        if (hidden(block.asItem()) || hidden(next.asItem())) return;
        registry.addRecipe(EmiWorldInteractionRecipe.builder()
                .id(id("patina_aging", BuiltInRegistries.BLOCK.getKey(block)))
                .leftInput(EmiStack.of(block))
                .rightInput(patina, false)
                .output(EmiStack.of(next))
                .supportsRecipeTree(false)
                .build());
        registry.addRecipe(EmiWorldInteractionRecipe.builder()
                .id(id("patina_scraping", BuiltInRegistries.BLOCK.getKey(next)))
                .leftInput(EmiStack.of(next))
                .rightInput(EmiIngredient.of(ItemTags.AXES), true)
                .output(patina)
                .output(EmiStack.of(block))
                .supportsRecipeTree(false)
                .build());
    }

    private static boolean hidden(Item item) {
        return item == Items.AIR || ReliableRemoverCompat.isLoaded() && ReliableRemoverCompat.isHiddenFromViewers(item);
    }

    private static ResourceLocation id(String kind, ResourceLocation block) {
        return ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "/world/" + kind + "/" + block.getNamespace() + "/" + block.getPath());
    }
}

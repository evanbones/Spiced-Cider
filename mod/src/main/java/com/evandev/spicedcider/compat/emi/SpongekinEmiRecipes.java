package com.evandev.spicedcider.compat.emi;

import com.evandev.spicedcider.SpicedCider;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiWorldInteractionRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public class SpongekinEmiRecipes {
    private static final ResourceLocation SPONGEKIN = ResourceLocation.fromNamespaceAndPath("bountifulfares", "spongekin");

    public static void register(EmiRegistry registry) {
        Item spongekin = BuiltInRegistries.ITEM.get(SPONGEKIN);
        if (spongekin == Items.AIR) return;
        registry.addRecipe(EmiWorldInteractionRecipe.builder()
                .id(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "/world/spongekin_stripping"))
                .leftInput(EmiStack.of(spongekin))
                .rightInput(EmiIngredient.of(ItemTags.AXES), true)
                .output(EmiStack.of(Items.WET_SPONGE))
                .build());
        registry.addRecipe(EmiWorldInteractionRecipe.builder()
                .id(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "/world/spongekin_shearing"))
                .leftInput(EmiStack.of(spongekin))
                .rightInput(EmiStack.of(Items.SHEARS), true)
                .output(EmiStack.of(Items.WET_SPONGE))
                .build());
    }
}

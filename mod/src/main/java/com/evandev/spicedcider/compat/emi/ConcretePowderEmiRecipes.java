package com.evandev.spicedcider.compat.emi;

import com.evandev.spicedcider.SpicedCider;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiWorldInteractionRecipe;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ConcretePowderBlock;
import net.minecraft.world.level.material.Fluids;

public class ConcretePowderEmiRecipes {

    public static void register(EmiRegistry registry) {
        for (Block block : BuiltInRegistries.BLOCK) {
            if (!(block instanceof ConcretePowderBlock powder)) continue;
            Item input = block.asItem();
            Item output = powder.concrete.asItem();
            if (input == Items.AIR || output == Items.AIR) continue;
            ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
            registry.addRecipe(EmiWorldInteractionRecipe.builder()
                    .id(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "/world/concrete_hardening/" + id.getNamespace() + "/" + id.getPath()))
                    .leftInput(EmiStack.of(input))
                    .rightInput(EmiStack.of(Fluids.WATER, 1000), true)
                    .output(EmiStack.of(output))
                    .build());
        }
    }
}

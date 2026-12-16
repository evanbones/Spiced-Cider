package com.evandev.spicedcider.compat.emi;

import com.evandev.spicedcider.SpicedCider;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.recipe.EmiCompostingRecipe;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.ComposterBlock;
import net.neoforged.neoforge.registries.datamaps.builtin.Compostable;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;

public class DataMapCompostingEmiRecipes {

    public static void register(EmiRegistry registry) {
        for (Item item : BuiltInRegistries.ITEM) {
            if (ComposterBlock.COMPOSTABLES.containsKey(item)) continue;
            Compostable compostable = item.builtInRegistryHolder().getData(NeoForgeDataMaps.COMPOSTABLES);
            if (compostable == null || compostable.chance() <= 0) continue;
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            registry.addRecipe(new EmiCompostingRecipe(EmiStack.of(item), compostable.chance(),
                    ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "/composting/" + id.getNamespace() + "/" + id.getPath())));
        }
    }
}

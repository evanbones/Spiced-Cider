package com.evandev.spicedcider.compat.supplementaries;

import com.evandev.spicedcider.content.soap.Washing;
import com.evandev.spicedcider.registry.ModFluids;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiWorldInteractionRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import net.mehvahdjukaar.moonlight.api.set.BlocksColorAPI;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluids;

import java.util.ArrayList;
import java.util.List;

public class SoapyWashingEmi {
    public static void register(EmiRegistry registry, EmiStack basin) {
        EmiStack soapy = EmiStack.of(ModFluids.SOAPY_WATER.get(), 1000);
        registry.addRecipe(EmiWorldInteractionRecipe.builder()
                .id(ResourceLocation.fromNamespaceAndPath("spicedcider", "/world/basin_soap"))
                .leftInput(EmiStack.of(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("supplementaries", "soap"))))
                .rightInput(basin, true)
                .rightInput(EmiStack.of(Fluids.WATER, 1000), false)
                .output(soapy)
                .build());
        EmiStack cost = EmiStack.of(ModFluids.SOAPY_WATER.get(), Washing.soapyCost(64));
        for (String key : BlocksColorAPI.getItemKeys()) {
            HolderSet<Item> set = BlocksColorAPI.getItemHolderSet(key);
            if (set == null) continue;
            Item plain = null;
            List<EmiStack> dyed = new ArrayList<>();
            for (Holder<Item> holder : set) {
                ItemStack clean = SoapyUndye.undyed(new ItemStack(holder.value()));
                if (clean == null) continue;
                if (plain == null) plain = clean.getItem();
                dyed.add(EmiStack.of(holder.value(), 64));
            }
            if (plain == null || dyed.isEmpty()) continue;
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(plain);
            registry.addRecipe(EmiWorldInteractionRecipe.builder()
                    .id(ResourceLocation.fromNamespaceAndPath("spicedcider", "/world/basin_soapy_washing/" + id.getNamespace() + "/" + id.getPath()))
                    .leftInput(EmiIngredient.of(dyed))
                    .rightInput(basin, true)
                    .rightInput(cost, false)
                    .output(EmiStack.of(plain, 64))
                    .build());
        }
    }
}

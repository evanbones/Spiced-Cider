package com.evandev.spicedcider.recipe;

import com.evandev.spicedcider.compat.farmersdelight.VehicleSalvage;
import com.evandev.spicedcider.registry.ModRecipeSerializers;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class VehicleUnloadingRecipe extends CustomRecipe {
    public static final RecipeSerializer<VehicleUnloadingRecipe> SERIALIZER = new SimpleCraftingRecipeSerializer<>(VehicleUnloadingRecipe::new);

    public VehicleUnloadingRecipe(CraftingBookCategory category) {
        super(category);
    }

    private static int vehicleSlot(CraftingInput input) {
        int found = -1;
        for (int i = 0; i < input.size(); i++) {
            if (input.getItem(i).isEmpty()) continue;
            if (found >= 0) return -1;
            found = i;
        }
        return found;
    }

    @Nullable
    private static VehicleSalvage.Split split(CraftingInput input) {
        if (!ModList.get().isLoaded("farmersdelight")) return null;
        int slot = vehicleSlot(input);
        return slot < 0 ? null : VehicleSalvage.split(input.getItem(slot));
    }

    @Override
    public boolean matches(@NotNull CraftingInput input, @NotNull Level level) {
        return split(input) != null;
    }

    @Override
    public @NotNull ItemStack assemble(@NotNull CraftingInput input, HolderLookup.@NotNull Provider registries) {
        VehicleSalvage.Split split = split(input);
        return split == null ? ItemStack.EMPTY : split.cargo().copy();
    }

    @Override
    public @NotNull NonNullList<ItemStack> getRemainingItems(@NotNull CraftingInput input) {
        NonNullList<ItemStack> remaining = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        VehicleSalvage.Split split = split(input);
        int slot = vehicleSlot(input);
        if (split != null && slot >= 0) remaining.set(slot, split.vehicle().copy());
        return remaining;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 1;
    }

    @Override
    public @NotNull RecipeSerializer<?> getSerializer() {
        return ModRecipeSerializers.VEHICLE_UNLOADING.get();
    }
}

package com.evandev.spicedcider.compat.farmersdelight;

import net.minecraft.client.Minecraft;
import net.minecraft.world.item.crafting.RecipeManager;
import org.jetbrains.annotations.Nullable;

final class ClientRecipes {
    @Nullable
    static RecipeManager get() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.getConnection() == null ? null : minecraft.getConnection().getRecipeManager();
    }
}

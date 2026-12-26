package com.evandev.spicedcider.compat.emi;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.content.haunting.SoulHaunting;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.List;

public class SoulCampfireHauntingEmiRecipe extends BasicEmiRecipe {
    private static final ResourceLocation SOUL_FIRE = ResourceLocation.withDefaultNamespace("block/soul_fire_0");

    private SoulCampfireHauntingEmiRecipe(EmiRecipeCategory category, ResourceLocation id, Ingredient input, ItemStack output) {
        super(category, id, 82, 38);
        this.inputs = List.of(EmiIngredient.of(input));
        this.outputs = List.of(EmiStack.of(output));
    }

    public static void register(EmiRegistry registry) {
        EmiStack campfire = EmiStack.of(Items.SOUL_CAMPFIRE);
        EmiRecipeCategory category = new EmiRecipeCategory(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "soul_campfire_haunting"), campfire);
        registry.addCategory(category);
        registry.addWorkstation(category, campfire);
        RegistryAccess registries = Minecraft.getInstance().level.registryAccess();
        for (RecipeHolder<?> holder : SoulHaunting.recipes(registry.getRecipeManager())) {
            List<Ingredient> ingredients = holder.value().getIngredients();
            ItemStack output = holder.value().getResultItem(registries);
            if (ingredients.isEmpty() || ingredients.getFirst().hasNoItems() || output.isEmpty()) continue;
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "/soul_campfire_haunting/" + holder.id().getNamespace() + "/" + holder.id().getPath());
            registry.addRecipe(new SoulCampfireHauntingEmiRecipe(category, id, ingredients.getFirst(), output));
        }
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        widgets.addFillingArrow(24, 5, 50 * SoulHaunting.CAMPFIRE_TIME).tooltip((mouseX, mouseY) -> List.of(ClientTooltipComponent.create(
                Component.translatable("emi.cooking.time", SoulHaunting.CAMPFIRE_TIME / 20.0F).getVisualOrderText())));
        widgets.addDrawable(1, 22, 16, 16, (graphics, mouseX, mouseY, delta) -> {
            TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(SOUL_FIRE);
            graphics.blit(0, 0, 0, 16, 16, sprite);
        });
        widgets.addSlot(this.inputs.getFirst(), 0, 4);
        widgets.addSlot(this.outputs.getFirst(), 56, 0).large(true).recipeContext(this);
    }
}

package com.evandev.spicedcider.compat.emi;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.content.dripping.DryMortars;
import com.evandev.spicedcider.client.inventory.InventoryTabButton;
import com.evandev.spicedcider.compat.create.BasinStirring;
import com.evandev.spicedcider.compat.reliableremover.ReliableRemoverCompat;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.VanillaEmiRecipeCategories;
import dev.emi.emi.api.stack.Comparison;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.Bounds;
import dev.emi.emi.registry.EmiRecipes;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;

import java.util.Set;

@EmiEntrypoint
public class SpicedCiderEmiPlugin implements EmiPlugin {
    private static final Set<String> DUPLICATE_INFO_NAMESPACES = Set.of("mynethersdelight", "exposure");
    private static final Set<ResourceLocation> OVEN_CATEGORIES = Set.of(ResourceLocation.fromNamespaceAndPath("culturaldelights", "shapeless_baking"),
            ResourceLocation.fromNamespaceAndPath("culturaldelights", "shaped_baking"), ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "baking"),
            VanillaEmiRecipeCategories.SMOKING.getId());
    private static final ResourceLocation WOODWORKS_SAWING = ResourceLocation.fromNamespaceAndPath("woodworks", "sawing");
    private static final ResourceLocation CREATE_MIXING = ResourceLocation.fromNamespaceAndPath("create", "mixing");
    private static final String STATUE_MENUS = "fuzs.statuemenus.";
    private static final int STATUE_TAB_WIDTH = 32;
    private static final ResourceLocation MORTAR = ResourceLocation.fromNamespaceAndPath("manual_labour", "mortar");

    @Override
    public void register(EmiRegistry registry) {
        registry.addGenericExclusionArea((screen, consumer) -> {
            for (var child : screen.children()) {
                if (child instanceof InventoryTabButton tab && tab.active) {
                    consumer.accept(new Bounds(tab.getX(), tab.getY(), tab.getWidth(), tab.getHeight()));
                }
            }
            if (screen instanceof AbstractContainerScreen<?> container && screen.getClass().getName().startsWith(STATUE_MENUS)) {
                consumer.accept(new Bounds(container.getGuiLeft() - STATUE_TAB_WIDTH, container.getGuiTop(), STATUE_TAB_WIDTH, container.getYSize()));
            }
        });
        if (ModList.get().isLoaded("slime_time")) {
            SlimeColorCraftingEmiRecipes.register(registry);
        }
        if (SpicedCiderConfig.clientOr(SpicedCiderConfig.CLIENT.emiTappingCategory, false) && ModList.get().isLoaded("nomansland")) {
            TappingEmiRecipe.register(registry);
        }
        if (ModList.get().isLoaded("create")) {
            BrewingEmiRecipe.register(registry);
        }
        if (ModList.get().isLoaded("abundant_atmosphere")) {
            MossShearingEmiRecipes.register(registry);
        }
        if (ModList.get().isLoaded("etcetera")) {
            ChiselingEmiRecipes.register(registry);
        }
        if (ModList.get().isLoaded("clayworks")) {
            KilnBakingEmi.register(registry);
        }
        if (ModList.get().isLoaded("bountifulfares")) {
            SpongekinEmiRecipes.register(registry);
        }
        if (ModList.get().isLoaded("create")) {
            addMixingWorkstations(registry);
            addOvenWorkstation(registry);
            BasinWashingEmiRecipes.register(registry);
            if (SpicedCiderConfig.clientOr(SpicedCiderConfig.CLIENT.emiCreateFanRework, false) && SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.soulCampfireHaunting, true)) {
                SoulCampfireHauntingEmiRecipe.register(registry);
            }
            if (ModList.get().isLoaded("moonlight") && SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.basinDyeing, false)) {
                BasinDyeingEmiRecipe.register(registry);
            }
        }
        CastingEmiRecipes.register(registry);
        StoneGenerationEmiRecipes.register(registry);
        DataMapCompostingEmiRecipes.register(registry);
        if (SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.features.get("concretePowderItemsHarden"), false)) {
            ConcretePowderEmiRecipes.register(registry);
        }
        if (ModList.get().isLoaded("modestmining")) {
            JavelinRepairEmiRecipes.register(registry);
        }
        if (ModList.get().isLoaded("horseman")) {
            ComponentTransferringEmiRecipes.register(registry);
        }
        if (ModList.get().isLoaded("valhelsia_structures")) {
            ToolCraftingEmiRecipes.register(registry);
        }
        VehicleEmiRecipes.register(registry);
        RepairMaterialTagEmiRecipes.register(registry);
        RemovedRepairEmiRecipes.register(registry);
        TanningEmiRecipe.register(registry);
        LootEmiCategories.register(registry);
        CopperPatinaEmiRecipes.register(registry);
        if (SpicedCiderConfig.clientOr(SpicedCiderConfig.CLIENT.emiHideSmithingCategory, false)) {
            registry.removeRecipes(recipe -> recipe.getCategory() == VanillaEmiRecipeCategories.SMITHING);
        }
        registry.removeRecipes(recipe -> recipe.getCategory() == VanillaEmiRecipeCategories.ANVIL_REPAIRING && recipe.getId() == null);
        registry.removeRecipes(recipe -> recipe.getCategory() == VanillaEmiRecipeCategories.INFO && recipe.getId() == null
                && !recipe.getInputs().isEmpty()
                && recipe.getInputs().stream().flatMap(input -> input.getEmiStacks().stream())
                .allMatch(stack -> DUPLICATE_INFO_NAMESPACES.contains(stack.getId().getNamespace())));
        if (ReliableRemoverCompat.isLoaded()) {
            registry.removeRecipes(recipe -> recipe.getCategory() == VanillaEmiRecipeCategories.GRINDING
                    && recipe.getInputs().stream().anyMatch(SpicedCiderEmiPlugin::isRemovedIngredient));
        }
        AnvilSmithingEmiRecipe.register(registry);
        if (ModList.get().isLoaded("vanity")) {
            TrimStylingEmiRecipe.register(registry);
        }
        if (ModList.get().isLoaded("farmersdelight")) {
            registry.addWorkstation(VanillaEmiRecipeCategories.CAMPFIRE_COOKING,
                    EmiStack.of(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("farmersdelight", "stove"))));
        }
        if (ModList.get().isLoaded("create") && ModList.get().isLoaded("woodworks")) {
            EmiStack saw = EmiStack.of(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("create", "mechanical_saw")));
            registry.addDeferredRecipes(consumer -> EmiRecipes.categories.stream()
                    .filter(category -> WOODWORKS_SAWING.equals(category.getId()))
                    .forEach(category -> registry.addWorkstation(category, saw)));
        }
        if (ModList.get().isLoaded("supplementaries")) {
            registry.setDefaultComparison(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("supplementaries", "cartographers_quill")), Comparison.compareComponents());
        }
        if (ModList.get().isLoaded("supplementaries") && ModList.get().isLoaded("quark")) {
            PathfinderQuillEmi.register(registry);
        }
    }

    private static void addOvenWorkstation(EmiRegistry registry) {
        BuiltInRegistries.ITEM.getOptional(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "brick_oven")).ifPresent(oven ->
                registry.addDeferredRecipes(consumer -> EmiRecipes.categories.stream()
                        .filter(category -> OVEN_CATEGORIES.contains(category.getId()))
                        .forEach(category -> registry.addWorkstation(category, EmiStack.of(oven)))));
    }

    private static void addMixingWorkstations(EmiRegistry registry) {
        EmiStack basin = EmiStack.of(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("create", "basin")));
        EmiIngredient spoons = EmiIngredient.of(BasinStirring.SPOONS);
        registry.addDeferredRecipes(consumer -> EmiRecipes.categories.stream()
                .filter(category -> CREATE_MIXING.equals(category.getId()))
                .forEach(category -> {
                    registry.addWorkstation(category, basin);
                    registry.addWorkstation(category, spoons);
                    if (!DryMortars.enabled()) BuiltInRegistries.ITEM.getOptional(MORTAR).ifPresent(mortar -> registry.addWorkstation(category, EmiStack.of(mortar)));
                }));
    }

    private static boolean isRemovedIngredient(EmiIngredient ingredient) {
        var stacks = ingredient.getEmiStacks();
        return !stacks.isEmpty() && stacks.stream().allMatch(stack -> !stack.getItemStack().isEmpty()
                && ReliableRemoverCompat.isHiddenFromViewers(stack.getItemStack().getItem()));
    }
}

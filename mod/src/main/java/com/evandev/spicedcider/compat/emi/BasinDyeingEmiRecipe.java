package com.evandev.spicedcider.compat.emi;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.compat.create.BasinDyeing;
import com.evandev.spicedcider.content.dyeing.DyeMixing;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.GeneratedSlotWidget;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.Tags;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class BasinDyeingEmiRecipe extends BasicEmiRecipe {
    private static final ResourceLocation BASIN = ResourceLocation.fromNamespaceAndPath("create", "basin");
    private final boolean randomColor;
    private final Item item;

    private BasinDyeingEmiRecipe(EmiRecipeCategory category, ResourceLocation id, List<EmiIngredient> inputs, EmiStack output, boolean randomColor, Item item) {
        super(category, id, 118, 18);
        this.inputs = inputs;
        this.outputs = List.of(output);
        this.randomColor = randomColor;
        this.item = item;
    }

    public static void register(EmiRegistry registry) {
        EmiStack basin = EmiStack.of(BuiltInRegistries.ITEM.get(BASIN));
        EmiRecipeCategory category = new EmiRecipeCategory(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "basin_dyeing"), basin);
        registry.addCategory(category);
        registry.addWorkstation(category, basin);
        EmiStack water = EmiStack.of(Fluids.WATER, BasinDyeing.BOTTLE);

        Item bottle = BasinDyeing.dyeBottle();
        if (bottle != null) {
            for (DyeColor color : DyeColor.values()) {
                add(registry, category, "dye_bottle/" + color.getName(), List.of(EmiStack.of(Items.GLASS_BOTTLE), dye(color), water),
                        EmiStack.of(BasinDyeing.fillBottle(bottle, color.getTextureDiffuseColor())), false, bottle);
            }
        }

        Map<String, List<Item>> families = new LinkedHashMap<>();
        for (Item item : BuiltInRegistries.ITEM) {
            if (item == bottle || item.getDefaultInstance().is(ItemTags.DYEABLE)) continue;
            String family = DyeMixing.family(item);
            if (family != null) families.computeIfAbsent(family, f -> new ArrayList<>()).add(item);
        }
        for (Map.Entry<String, List<Item>> family : families.entrySet()) {
            if (family.getValue().size() < 2) continue;
            for (DyeColor color : DyeColor.values()) {
                Item result = DyeMixing.colored(family.getKey(), color);
                if (result == null || result == Items.AIR) continue;
                List<EmiStack> sources = new ArrayList<>();
                for (Item source : family.getValue()) {
                    if (source != result && DyeMixing.recolored(source, color) == result) sources.add(EmiStack.of(source));
                }
                if (sources.isEmpty()) continue;
                ResourceLocation key = BuiltInRegistries.ITEM.getKey(result);
                add(registry, category, key.getNamespace() + "/" + key.getPath(), List.of(EmiIngredient.of(sources), dye(color), water), EmiStack.of(result), false, result);
            }
        }

        EmiIngredient dyes = EmiIngredient.of(Tags.Items.DYES);
        for (Item item : BuiltInRegistries.ITEM) {
            if (!item.getDefaultInstance().is(ItemTags.DYEABLE)) continue;
            ResourceLocation key = BuiltInRegistries.ITEM.getKey(item);
            add(registry, category, "dyeable/" + key.getNamespace() + "/" + key.getPath(), List.of(EmiStack.of(item), dyes, water), EmiStack.of(item), true, item);
        }
    }

    private static EmiIngredient dye(DyeColor color) {
        return EmiIngredient.of(TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "dyes/" + color.getName())));
    }

    private static void add(EmiRegistry registry, EmiRecipeCategory category, String path, List<EmiIngredient> inputs, EmiStack output, boolean randomColor, Item item) {
        registry.addRecipe(new BasinDyeingEmiRecipe(category, ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "/basin_dyeing/" + path), inputs, output, randomColor, item));
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        for (int i = 0; i < this.inputs.size(); i++) {
            widgets.addSlot(this.inputs.get(i), i * 18, 0);
        }
        widgets.addTexture(EmiTexture.EMPTY_ARROW, 62, 1);
        if (this.randomColor) {
            widgets.add(new GeneratedSlotWidget(random -> {
                ItemStack stack = this.item.getDefaultInstance();
                stack.set(DataComponents.DYED_COLOR, new DyedItemColor(random.nextInt(0xFFFFFF + 1), true));
                return EmiStack.of(stack);
            }, this.item.hashCode(), 100, 0)).recipeContext(this);
        } else {
            widgets.addSlot(this.outputs.getFirst(), 100, 0).recipeContext(this);
        }
    }
}

package com.evandev.spicedcider.datagen.providers;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.registry.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;

public class ModItemModelProvider extends ItemModelProvider {

    public ModItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, SpicedCider.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        handheldItem(ModItems.FIRE_STRIKER.get());

        basicItem(ModItems.GRAPPLING_HOOK.get());
        basicItem(ModItems.STICKY_GRAPPLING_HOOK.get());
        basicItem(ModItems.FLUX_HOOK.get());
        basicItem(ModItems.GOLD_HOOK.get());
        basicItem(ModItems.HEAVY_HOOK.get());
        basicItem(ModItems.LIGHT_HOOK.get());
        basicItem(ModItems.DOUBLE_HOOK.get());
        basicItem(ModItems.ADAMANTITE_HOOK.get());
        basicItem(ModItems.PRISMARITE_HOOK.get());
        basicItem(ModItems.FEATHERLIGHT_HOOK.get());
        basicItem(ModItems.NECROMIUM_HOOK.get());
        withExistingParent("adamantite_fishing_rod_cast", mcLoc("item/fishing_rod"))
                .texture("layer0", modLoc("item/adamantite_fishing_rod_cast"));
        withExistingParent("adamantite_fishing_rod", mcLoc("item/handheld_rod"))
                .texture("layer0", modLoc("item/adamantite_fishing_rod"))
                .override()
                .predicate(mcLoc("cast"), 1.0F)
                .model(getExistingFile(modLoc("item/adamantite_fishing_rod_cast")))
                .end();

        withExistingParent("rubber_cable", "item/generated")
                .texture("layer0", modLoc("item/cable"));

        ModItems.BALLOONS.values().forEach(balloon -> basicItem(balloon.get()));
        basicItem(ModItems.BLAST_PROOF_PLATING.get());
        basicItem(ModItems.MISCHIEF_HELMET.get());
        basicItem(ModItems.MISCHIEF_CHESTPLATE.get());
        basicItem(ModItems.MISCHIEF_LEGGINGS.get());
        basicItem(ModItems.MISCHIEF_BOOTS.get());
        basicItem(ModItems.CAST_IRON_INGOT.get());
        basicItem(ModItems.CAST_IRON_NUGGET.get());
        basicItem(ModItems.CAST_IRON_SHEET.get());
        basicItem(ModItems.DIAMOND_PLATING.get());
        withExistingParent("incomplete_diamond_plating", "item/generated").texture("layer0", modLoc("item/incomplete_diamond_plating"));
        ModItems.SHEET_INGOTS.keySet().forEach(metal -> withExistingParent(metal + "_sheet", "item/generated")
                .texture("layer0", modLoc("item/" + metal + "_sheet")));
        withExistingParent("cast_iron_block", modLoc("block/cast_iron_block"));
        basicItem(ModItems.TALLOW.get());
        basicItem(ModItems.WORM.get());
        basicItem(ModItems.GOLDEN_WORM.get());
        basicItem(ModItems.RUINED_PAGE.get());
        basicItem(ModItems.GEODE.get());
        basicItem(ModItems.DEEPSLATE_GEODE.get());
        basicItem(ModItems.BLACKSTONE_GEODE.get());
        basicItem(ModItems.CACAO_POD.get());
        withExistingParent("tallow_block", modLoc("block/tallow_block"));
        if (ModItems.TWISTED_SIGN != null) {
            basicItem(ModItems.TWISTED_SIGN.get());
            basicItem(ModItems.TWISTED_HANGING_SIGN.get());
            basicItem(ModItems.TWISTED_BOAT.get());
            basicItem(ModItems.TWISTED_CHEST_BOAT.get());
        }
    }

    public @NotNull ItemModelBuilder handheldItem(@NotNull Item item) {
        String name = BuiltInRegistries.ITEM.getKey(item).getPath();
        return withExistingParent(name, "item/handheld")
                .texture("layer0", modLoc("item/" + name));
    }
}
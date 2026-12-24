package com.evandev.spicedcider.compat.everycompat;

import com.evandev.spicedcider.content.item.VehicleItem;
import com.evandev.spicedcider.entities.vehicle.VehicleKind;
import com.evandev.spicedcider.registry.ModItems;
import com.evandev.spicedcider.registry.ModTags;
import net.mehvahdjukaar.every_compat.api.EveryCompatAPI;
import net.mehvahdjukaar.every_compat.api.ItemOnlyEntrySet;
import net.mehvahdjukaar.every_compat.api.PaletteStrategies;
import net.mehvahdjukaar.every_compat.api.PaletteStrategy;
import net.mehvahdjukaar.every_compat.api.SimpleModule;
import net.mehvahdjukaar.moonlight.api.resources.BlockTypeResTransformer;
import net.mehvahdjukaar.moonlight.api.set.wood.VanillaWoodTypes;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;

public class VehiclesModule extends SimpleModule {
    private static final PaletteStrategy SHADED_PLANKS = PaletteStrategies.registerCached((wood, manager) ->
            PaletteStrategies.makePaletteFromChild(wood, manager, "planks", null, palette -> {
                palette.increaseDown();
                palette.increaseDown();
            }));

    public VehiclesModule() {
        super("spicedcider", "scv", "everycomp");
        for (VehicleKind kind : VehicleKind.values()) {
            addEntry(ItemOnlyEntrySet.builder(WoodType.class, kind.id, () -> ModItems.vehicle(kind), () -> VanillaWoodTypes.OAK, wood -> create(kind, wood))
                    .addTextureM(modRes("item/oak_" + kind.id), modRes("item/" + kind.id + "_mask"), SHADED_PLANKS)
                    .addTextureM(modRes("entity/vehicle/oak_" + kind.id), modRes("entity/vehicle/" + kind.id + "_mask"), PaletteStrategies.PLANKS_STANDARD)
                    .addTag(ModTags.Items.vehicles(kind), Registries.ITEM)
                    .addRecipe(modRes("oak_" + kind.id))
                    .noTab()
                    .build());
        }
    }

    private VehicleItem create(VehicleKind kind, WoodType wood) {
        ResourceLocation id = makeMyRes(shortenedId() + "/" + wood.getNamespace() + "/" + wood.getTypeName() + "_" + kind.id);
        String texture = BlockTypeResTransformer.replaceTypeNoNamespace("entity/vehicle/oak_" + kind.id, wood, id, "oak");
        return new VehicleItem(kind, BuiltInRegistries.BLOCK.getKey(wood.planks), id.withPath("textures/" + texture + ".png"));
    }

    public static void register() {
        EveryCompatAPI.registerModule(new VehiclesModule());
    }
}

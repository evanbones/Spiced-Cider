package com.evandev.spicedcider.compat.everycompat;

import com.evandev.spicedcider.compat.nomansland.TrimmedPlankShapes;
import net.mehvahdjukaar.every_compat.api.EveryCompatAPI;
import net.mehvahdjukaar.every_compat.api.SimpleEntrySet;
import net.mehvahdjukaar.every_compat.api.SimpleModule;
import net.mehvahdjukaar.moonlight.api.resources.BlockTypeResTransformer;
import net.mehvahdjukaar.moonlight.api.set.wood.VanillaWoodTypes;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class TrimmedPlankShapesModule extends SimpleModule {
    private static final String SIDE = "nomansland:block/vanilla_woods/trimmed_oak_planks";
    private static final String END = "nomansland:block/vanilla_woods/trimmed_oak_planks_top";

    public TrimmedPlankShapesModule() {
        super("spicedcider", "sc", "everycomp");
        addEntry(SimpleEntrySet.builder(WoodType.class, "stairs", "trimmed", () -> TrimmedPlankShapes.OAK_STAIRS.get(), () -> VanillaWoodTypes.OAK,
                        w -> new StairBlock(trimmed(w).defaultBlockState(), TrimmedPlankShapes.properties(trimmed(w))))
                .addCondition(w -> trimmed(w) != null)
                .addModelTransform(TrimmedPlankShapesModule::textures)
                .addTag(BlockTags.MINEABLE_WITH_AXE, Registries.BLOCK)
                .addTag(BlockTags.WOODEN_STAIRS, Registries.BLOCK)
                .addTag(ItemTags.WOODEN_STAIRS, Registries.ITEM)
                .addRecipe(modRes("trimmed_oak_stairs"))
                .setTabKey(CreativeModeTabs.BUILDING_BLOCKS)
                .build());
        addEntry(SimpleEntrySet.builder(WoodType.class, "slab", "trimmed", () -> TrimmedPlankShapes.OAK_SLAB.get(), () -> VanillaWoodTypes.OAK,
                        w -> new SlabBlock(TrimmedPlankShapes.properties(trimmed(w))))
                .addCondition(w -> trimmed(w) != null)
                .addModelTransform(TrimmedPlankShapesModule::textures)
                .addTag(BlockTags.MINEABLE_WITH_AXE, Registries.BLOCK)
                .addTag(BlockTags.WOODEN_SLABS, Registries.BLOCK)
                .addTag(ItemTags.WOODEN_SLABS, Registries.ITEM)
                .addRecipe(modRes("trimmed_oak_slab"))
                .setTabKey(CreativeModeTabs.BUILDING_BLOCKS)
                .build());
    }

    private static void textures(BlockTypeResTransformer<WoodType> m) {
        m.replaceWithTextureFromChild(SIDE, TrimmedPlankShapesModule::trimmed, path -> !path.matches(".*_(lower|middle|upper|top)$"))
                .replaceWithTextureFromChild(END, TrimmedPlankShapesModule::trimmed, path -> path.endsWith("_top"));
    }

    @Nullable
    public static Block trimmed(WoodType w) {
        String name = "trimmed_" + w.getTypeName() + "_planks";
        List<ResourceLocation> ids = new ArrayList<>(List.of(ResourceLocation.fromNamespaceAndPath(w.getNamespace(), name),
                ResourceLocation.fromNamespaceAndPath("everycomp", "nml/" + w.getNamespace() + "/" + name)));
        if (w.getNamespace().equals("minecraft")) ids.add(ResourceLocation.fromNamespaceAndPath("nomansland", name));
        for (ResourceLocation id : ids) {
            Block block = BuiltInRegistries.BLOCK.getOptional(id).orElse(null);
            if (block != null) return block;
        }
        return null;
    }

    public static void register() {
        EveryCompatAPI.registerModule(new TrimmedPlankShapesModule());
    }
}

package com.evandev.spicedcider.compat.slimebiome;

import cc.cassian.slime.api.SlimeColor;
import cc.cassian.slime.api.VariatedSlimeAccess;
import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.registry.ModBlocks;
import com.evandev.spicedcider.registry.ModItems;
import com.snowdropp.slimebiome.SlimeBiome;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class ColoredOozes {
    public static final TagKey<Block> OOZE = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "ooze"));
    public static final TagKey<Block> OOZE_COATINGS = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "ooze_coatings"));
    private static final ResourceLocation LIME_OOZE = ResourceLocation.fromNamespaceAndPath(SlimeBiome.MODID, "ooze");
    private static final ResourceLocation LIME_COATING = ResourceLocation.fromNamespaceAndPath(SlimeBiome.MODID, "ooze_coating");
    private static final Map<SlimeColor, DeferredBlock<Block>> BLOCKS = new EnumMap<>(SlimeColor.class);
    private static final Map<SlimeColor, DeferredBlock<Block>> COATINGS = new EnumMap<>(SlimeColor.class);
    private static final List<DeferredItem<BlockItem>> ITEMS = new ArrayList<>();
    @Nullable
    private static SlimeColor spreading;

    public static void register() {
        for (SlimeColor color : SlimeColor.VALUES) {
            if (color == SlimeColor.LIME) continue;
            BLOCKS.put(color, ModBlocks.BLOCKS.register(color.getSerializedName() + "_ooze", () -> new ColoredOozeBlock(color, BlockBehaviour.Properties.of())));
            COATINGS.put(color, ModBlocks.BLOCKS.register(color.getSerializedName() + "_ooze_coating", () -> new ColoredOozeCoatingBlock(color, BlockBehaviour.Properties.of())));
        }
        BLOCKS.values().forEach(block -> ITEMS.add(ModItems.ITEMS.registerSimpleBlockItem(block)));
        COATINGS.values().forEach(block -> ITEMS.add(ModItems.ITEMS.registerSimpleBlockItem(block)));
    }

    public static void addToTabs(BuildCreativeModeTabContentsEvent event, CreativeModeTab.TabVisibility visibility) {
        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) ITEMS.forEach(item -> event.accept(new ItemStack(item.get()), visibility));
    }

    public static void beginSpread(Entity source) {
        spreading = source instanceof VariatedSlimeAccess slime ? slime.slimeTime$getVariant() : null;
    }

    public static void endSpread() {
        spreading = null;
    }

    public static BlockState recolor(BlockState state) {
        if (spreading == null || spreading == SlimeColor.LIME) return state;
        if (state.getBlockHolder().is(LIME_OOZE)) return BLOCKS.get(spreading).get().defaultBlockState();
        if (state.getBlockHolder().is(LIME_COATING)) return COATINGS.get(spreading).get().withPropertiesOf(state);
        return state;
    }

    public static boolean matches(BlockState state, Holder<Block> holder) {
        return holder.is(LIME_OOZE) && state.is(OOZE) || holder.is(LIME_COATING) && state.is(OOZE_COATINGS);
    }

    static void colorNewSlimes(ServerLevel level, BlockPos pos, SlimeColor color) {
        for (Slime slime : level.getEntitiesOfClass(Slime.class, AABB.ofSize(pos.getCenter(), 16.0, 16.0, 16.0),
                slime -> slime.tickCount == 0 && slime.getData(SlimeBiome.IS_FROM_OOZE_ATTACHMENT))) {
            ((VariatedSlimeAccess) slime).slimeTime$setVariant(color);
        }
    }
}

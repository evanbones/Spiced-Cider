package com.evandev.spicedcider.compat.bountifulfares;

import com.evandev.spicedcider.SpicedCider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.LinkedHashMap;
import java.util.Map;

public class PieSlices {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(SpicedCider.MOD_ID);
    private static final TagKey<Item> KNIVES = ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "tools/knife"));
    private static final Map<ResourceLocation, DeferredItem<Item>> SLICES = new LinkedHashMap<>();

    static {
        for (String whole : new String[]{"melon_pie", "orange_pie", "lemon_pie", "plum_pie", "hoary_pie", "mince_pie", "coconut_cake", "sponge_cake"}) {
            SLICES.put(ResourceLocation.fromNamespaceAndPath(BountifulFaresCompat.MOD_ID, whole),
                    ITEMS.register(whole + "_slice", () -> new Item(new Item.Properties()
                            .food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.3F).fast().build()))));
        }
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        modEventBus.addListener(PieSlices::buildContents);
        NeoForge.EVENT_BUS.addListener(PieSlices::onRightClickBlock);
    }

    private static void buildContents(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() != CreativeModeTabs.FOOD_AND_DRINKS) return;
        for (DeferredItem<Item> slice : SLICES.values()) {
            event.accept(slice.get(), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
        }
    }

    private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!event.getItemStack().is(KNIVES)) return;
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        DeferredItem<Item> slice = SLICES.get(BuiltInRegistries.BLOCK.getKey(state.getBlock()));
        if (slice == null) return;
        Property<?> property = state.getBlock().getStateDefinition().getProperty("bites");
        if (!(property instanceof IntegerProperty bites)) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
        if (level.isClientSide) return;
        Player player = event.getEntity();
        ItemStack piece = new ItemStack(slice.get());
        if (!player.getInventory().add(piece)) player.drop(piece, false);
        level.playSound(null, pos, SoundEvents.WOOL_BREAK, SoundSource.PLAYERS, 0.8F, 0.8F);
        int eaten = state.getValue(bites);
        if (bites.getPossibleValues().contains(eaten + 1)) {
            level.setBlock(pos, state.setValue(bites, eaten + 1), Block.UPDATE_ALL);
        } else {
            level.removeBlock(pos, false);
            level.gameEvent(player, GameEvent.BLOCK_DESTROY, pos);
        }
    }
}

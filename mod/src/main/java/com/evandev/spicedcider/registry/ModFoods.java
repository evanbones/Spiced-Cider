package com.evandev.spicedcider.registry;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.content.block.food.PizzaBlock;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class ModFoods {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(SpicedCider.MOD_ID);
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(SpicedCider.MOD_ID);
    private static final List<DeferredItem<? extends Item>> TAB = new ArrayList<>();

    public static final DeferredItem<Item> SWEET_BERRY_JAM = jam("sweet_berry_jam", null);
    public static final DeferredItem<Item> STRAWBERRY_JAM = jam("strawberry_jam", MobEffects.MOVEMENT_SPEED);
    public static final DeferredItem<Item> GLOW_BERRY_JAM = jam("glow_berry_jam", MobEffects.NIGHT_VISION);
    public static final DeferredItem<Item> ELDERBERRY_JAM = jam("elderberry_jam", null);
    public static final DeferredItem<Item> APPLE_BUTTER = jam("apple_butter", null);
    public static final DeferredItem<Item> CHERRY_JAM = jam("cherry_jam", null);
    public static final DeferredItem<Item> PLUM_JAM = jam("plum_jam", null);
    public static final DeferredItem<Item> PEAR_JAM = jam("pear_jam", null);
    public static final DeferredItem<Item> ORANGE_MARMALADE = jam("orange_marmalade", null);
    public static final DeferredItem<Item> LEMON_MARMALADE = jam("lemon_marmalade", null);
    public static final DeferredItem<Item> PASSION_FRUIT_JAM = jam("passion_fruit_jam", null);

    public static final DeferredItem<Item> MARGHERITA_PIZZA_SLICE = slice("margherita_pizza_slice", null);
    public static final DeferredItem<Item> MUSHROOM_PIZZA_SLICE = slice("mushroom_pizza_slice", null);
    public static final DeferredItem<Item> MEAT_LOVERS_PIZZA_SLICE = slice("meat_lovers_pizza_slice", MobEffects.DAMAGE_BOOST);
    public static final DeferredItem<Item> VEGGIE_PIZZA_SLICE = slice("veggie_pizza_slice", null);

    public static final DeferredBlock<PizzaBlock> MARGHERITA_PIZZA_BLOCK = pizzaBlock("margherita_pizza", MARGHERITA_PIZZA_SLICE);
    public static final DeferredBlock<PizzaBlock> MUSHROOM_PIZZA_BLOCK = pizzaBlock("mushroom_pizza", MUSHROOM_PIZZA_SLICE);
    public static final DeferredBlock<PizzaBlock> MEAT_LOVERS_PIZZA_BLOCK = pizzaBlock("meat_lovers_pizza", MEAT_LOVERS_PIZZA_SLICE);
    public static final DeferredBlock<PizzaBlock> VEGGIE_PIZZA_BLOCK = pizzaBlock("veggie_pizza", VEGGIE_PIZZA_SLICE);

    public static final DeferredItem<BlockItem> MARGHERITA_PIZZA = pizza("margherita_pizza", MARGHERITA_PIZZA_BLOCK);
    public static final DeferredItem<BlockItem> MUSHROOM_PIZZA = pizza("mushroom_pizza", MUSHROOM_PIZZA_BLOCK);
    public static final DeferredItem<BlockItem> MEAT_LOVERS_PIZZA = pizza("meat_lovers_pizza", MEAT_LOVERS_PIZZA_BLOCK);
    public static final DeferredItem<BlockItem> VEGGIE_PIZZA = pizza("veggie_pizza", VEGGIE_PIZZA_BLOCK);

    public static final DeferredItem<Item> SEAFOOD_CHOWDER = bowl("seafood_chowder", MobEffects.WATER_BREATHING);
    public static final DeferredItem<Item> TRUFFLE_RISOTTO = bowl("truffle_risotto", MobEffects.LUCK);
    public static final DeferredItem<Item> CHERRY_CLAFOUTIS = prepared("cherry_clafoutis", MobEffects.DIG_SPEED);
    public static final DeferredItem<Item> WHITE_STRAWBERRY_TART = prepared("white_strawberry_tart", MobEffects.MOVEMENT_SPEED);
    public static final DeferredItem<Item> CLOUD_MERINGUE = prepared("cloud_meringue", MobEffects.SLOW_FALLING);
    public static final DeferredItem<Item> FISH_SANDWICH = prepared("fish_sandwich", null);
    public static final DeferredItem<Item> HAM_AND_CHEESE_SANDWICH = prepared("ham_and_cheese_sandwich", null);
    public static final DeferredItem<Item> GRILLED_CHEESE = prepared("grilled_cheese", null);
    public static final DeferredItem<Item> JAM_TOAST = processed("jam_toast");

    private static FoodProperties.Builder food(int nutrition, float saturation, @Nullable Holder<MobEffect> effect) {
        FoodProperties.Builder builder = new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation);
        if (effect != null) builder.effect(() -> new MobEffectInstance(effect, 1200), 1.0F);
        return builder;
    }

    private static DeferredItem<Item> add(DeferredItem<Item> item) {
        TAB.add(item);
        return item;
    }

    private static DeferredItem<Item> jam(String name, @Nullable Holder<MobEffect> effect) {
        return add(ITEMS.register(name, () -> new Item(new Item.Properties().stacksTo(32).craftRemainder(Items.GLASS_BOTTLE)
                .food(food(4, 0.4F, effect).usingConvertsTo(Items.GLASS_BOTTLE).build()))));
    }

    private static DeferredItem<Item> slice(String name, @Nullable Holder<MobEffect> effect) {
        return ITEMS.register(name, () -> new Item(new Item.Properties().food(food(6, 0.6F, effect).build())));
    }

    private static DeferredItem<Item> processed(String name) {
        return add(ITEMS.register(name, () -> new Item(new Item.Properties().food(food(4, 0.5F, null).build()))));
    }

    private static DeferredItem<Item> prepared(String name, @Nullable Holder<MobEffect> effect) {
        return add(ITEMS.register(name, () -> new Item(new Item.Properties().food(food(6, 0.6F, effect).build()))));
    }

    private static DeferredItem<Item> bowl(String name, @Nullable Holder<MobEffect> effect) {
        return add(ITEMS.register(name, () -> new Item(new Item.Properties().stacksTo(32).craftRemainder(Items.BOWL)
                .food(food(8, 0.8F, effect).usingConvertsTo(Items.BOWL).build()))));
    }

    private static DeferredBlock<PizzaBlock> pizzaBlock(String name, DeferredItem<Item> slice) {
        return BLOCKS.register(name, () -> new PizzaBlock(BlockBehaviour.Properties.of()
                .strength(0.5F).sound(SoundType.WOOL).pushReaction(PushReaction.DESTROY).noOcclusion(), slice));
    }

    private static DeferredItem<BlockItem> pizza(String name, DeferredBlock<PizzaBlock> block) {
        DeferredItem<BlockItem> item = ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties().stacksTo(16)));
        TAB.add(item);
        return item;
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        modEventBus.addListener(ModFoods::buildContents);
    }

    private static void buildContents(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() != CreativeModeTabs.FOOD_AND_DRINKS) return;
        for (DeferredItem<? extends Item> item : TAB) {
            event.accept(item.get(), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
            if (item == MARGHERITA_PIZZA) event.accept(MARGHERITA_PIZZA_SLICE.get());
            if (item == MUSHROOM_PIZZA) event.accept(MUSHROOM_PIZZA_SLICE.get());
            if (item == MEAT_LOVERS_PIZZA) event.accept(MEAT_LOVERS_PIZZA_SLICE.get());
            if (item == VEGGIE_PIZZA) event.accept(VEGGIE_PIZZA_SLICE.get());
        }
    }
}

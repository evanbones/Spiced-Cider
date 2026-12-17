package com.evandev.spicedcider.util;

import com.evandev.spicedcider.registry.ModDataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeInput;

import java.util.Objects;
import java.util.function.BooleanSupplier;

public class CookieShapes {
    private static final ResourceLocation COOKIE_ID = ResourceLocation.fromNamespaceAndPath("snowyspirit", "gingerbread_cookie");
    private static final ThreadLocal<ItemStack[]> PENDING_MERGE = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> STRICT = ThreadLocal.withInitial(() -> false);
    private static Item cookie;

    public static boolean isCookie(ItemStack stack) {
        if (cookie == null) cookie = BuiltInRegistries.ITEM.get(COOKIE_ID);
        return cookie != Items.AIR && stack.is(cookie);
    }

    public static void assign(ItemStack stack, RandomSource random) {
        if (isCookie(stack) && !stack.has(ModDataComponents.COOKIE_SHAPE.get())) {
            stack.set(ModDataComponents.COOKIE_SHAPE.get(), random.nextInt(4));
        }
    }

    public static ItemStack shapeFromInput(ItemStack result, RecipeInput input) {
        if (!isCookie(result) || result.has(ModDataComponents.COOKIE_SHAPE.get())) return result;
        int seed = 0;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            seed = seed * 31 + (stack.isEmpty() ? 0 : BuiltInRegistries.ITEM.getKey(stack.getItem()).hashCode() * 17 + stack.getCount());
        }
        result.set(ModDataComponents.COOKIE_SHAPE.get(), Math.floorMod(Mth.murmurHash3Mixer(seed), 4));
        return result;
    }

    public static boolean differOnlyInShape(ItemStack a, ItemStack b) {
        if (STRICT.get() || a == b || !isCookie(a) || !isCookie(b)) return false;
        Integer shapeA = a.get(ModDataComponents.COOKIE_SHAPE.get());
        Integer shapeB = b.get(ModDataComponents.COOKIE_SHAPE.get());
        if (Objects.equals(shapeA, shapeB)) return false;
        ItemStack plainA = a.copy();
        ItemStack plainB = b.copy();
        plainA.remove(ModDataComponents.COOKIE_SHAPE.get());
        plainB.remove(ModDataComponents.COOKIE_SHAPE.get());
        if (!ItemStack.isSameItemSameComponents(plainA, plainB)) return false;
        PENDING_MERGE.set(new ItemStack[]{a, b});
        return true;
    }

    public static void beforeGrow(ItemStack stack, int amount) {
        ItemStack[] pair = PENDING_MERGE.get();
        if (pair == null) return;
        ItemStack other = pair[0] == stack ? pair[1] : pair[1] == stack ? pair[0] : null;
        if (other == null) return;
        PENDING_MERGE.remove();
        Integer shape = other.get(ModDataComponents.COOKIE_SHAPE.get());
        if (shape == null) return;
        if (amount > stack.getCount() || !stack.has(ModDataComponents.COOKIE_SHAPE.get())) {
            stack.set(ModDataComponents.COOKIE_SHAPE.get(), shape);
        }
    }

    public static boolean strictly(BooleanSupplier check) {
        boolean previous = STRICT.get();
        STRICT.set(true);
        try {
            return check.getAsBoolean();
        } finally {
            STRICT.set(previous);
        }
    }
}

package com.evandev.spicedcider.compat.modestmeals;

import com.evandev.modest_meals.food.FoodConsumption;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.EventHooks;

public final class BlockMeals {

    public static boolean canEat(Player player, ItemStack food) {
        if (ModList.get().isLoaded("modest_meals")) return Mm.canConsume(player, food);
        return player.canEat(false);
    }

    public static void eat(Player player, Level level, ItemStack food) {
        ItemStack eaten = food.copy();
        player.eat(level, eaten.copy());
        EventHooks.onItemUseFinish(player, eaten, 0, ItemStack.EMPTY);
    }

    private static final class Mm {
        static boolean canConsume(Player player, ItemStack food) {
            return FoodConsumption.canConsume(player, food);
        }
    }
}

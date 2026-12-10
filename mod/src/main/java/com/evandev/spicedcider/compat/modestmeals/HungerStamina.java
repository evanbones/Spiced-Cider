package com.evandev.spicedcider.compat.modestmeals;

import com.evandev.modest_meals.stamina.PlayerStamina;
import com.evandev.modest_meals.stamina.StaminaHelper;
import net.minecraft.world.entity.player.Player;

public final class HungerStamina {

    public static int remaining(Player player) {
        PlayerStamina stamina = StaminaHelper.get(player);
        return stamina.getData().isExhausted() ? -1 : stamina.getData().getRemaining();
    }

    public static int duration(Player player) {
        return StaminaHelper.get(player).getDurationInTicks();
    }
}

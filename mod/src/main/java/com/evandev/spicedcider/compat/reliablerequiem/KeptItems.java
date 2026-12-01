package com.evandev.spicedcider.compat.reliablerequiem;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

import java.lang.reflect.Method;
import java.util.Map;

public class KeptItems {
    private static Method getter;
    private static boolean resolved;

    // TODO: should probably make this less ugly w/ more rRequiem API stuff
    @SuppressWarnings("unchecked")
    public static Map<Integer, ItemStack> of(Player player) {
        if (!resolved) {
            resolved = true;
            if (ModList.get().isLoaded("reliable_requiem")) {
                try {
                    getter = Player.class.getMethod("reliableRequiem$getKeptItems");
                } catch (ReflectiveOperationException ignored) {
                }
            }
        }
        if (getter == null) return Map.of();
        try {
            Map<Integer, ItemStack> kept = (Map<Integer, ItemStack>) getter.invoke(player);
            return kept == null ? Map.of() : kept;
        } catch (ReflectiveOperationException e) {
            return Map.of();
        }
    }
}

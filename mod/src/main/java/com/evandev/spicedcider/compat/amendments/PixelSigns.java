package com.evandev.spicedcider.compat.amendments;

import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;

import java.lang.reflect.Method;

public final class PixelSigns {
    private static Boolean loaded;
    private static Method check;
    private static boolean checkFailed;

    public static boolean isPixelConsistent(BlockState state) {
        if (loaded == null) loaded = ModList.get() != null && ModList.get().isLoaded("amendments");
        if (!loaded) return false;
        if (!FMLEnvironment.dist.isClient() || checkFailed) return true;
        try {
            if (check == null) {
                check = Class.forName("net.mehvahdjukaar.amendments.configs.ClientConfigs").getMethod("isPixelConsistentSign", BlockState.class);
            }
            return (Boolean) check.invoke(null, state);
        } catch (Throwable t) {
            checkFailed = true;
            return true;
        }
    }
}

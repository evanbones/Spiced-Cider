package com.evandev.spicedcider.bootstrap;

import net.neoforged.fml.loading.FMLConfig;
import net.neoforged.fml.loading.ImmediateWindowHandler;
import net.neoforged.neoforgespi.earlywindow.GraphicsBootstrapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Locale;

public class SodiumEarlyWindowFix implements GraphicsBootstrapper {
    private static final Logger LOGGER = LogManager.getLogger("Cider Core");
    private static final String DRIPPY_PROVIDER = "drippy_early_window";
    private static final String SODIUM_MODULE = "sodium_service";
    private static final String COMMAND_LINE = "net.caffeinemc.mods.sodium.client.platform.windows.WindowsCommandLine";
    private static final long TIMEOUT_NANOS = 30_000_000_000L;

    @Override
    public String name() {
        return "spicedcider_sodium_early_window";
    }

    @Override
    public void bootstrap(String[] arguments) {
        if (!System.getProperty("os.name", "").toLowerCase(Locale.ROOT).startsWith("windows")) return;
        try {
            if (!FMLConfig.getBoolConfigValue(FMLConfig.ConfigValue.EARLY_WINDOW_CONTROL)) return;
            if (!DRIPPY_PROVIDER.equals(FMLConfig.getConfigValue(FMLConfig.ConfigValue.EARLY_WINDOW_PROVIDER))) return;
            Module sodium = SodiumEarlyWindowFix.class.getModule().getLayer().findModule(SODIUM_MODULE).orElse(null);
            if (sodium == null) return;
            Class<?> commandLine = Class.forName(sodium, COMMAND_LINE);
            if (commandLine == null) return;
            Field activeHook = accessible(commandLine, "ACTIVE_COMMAND_LINE_HOOK");
            Field provider = accessible(ImmediateWindowHandler.class, "provider");
            Thread thread = new Thread(() -> holdUntilWindowExists(activeHook, provider), "Cider Core early window fix");
            thread.setDaemon(true);
            thread.start();
        } catch (Throwable t) {
            LOGGER.warn("Could not keep Sodium's graphics driver workaround active for the early window", t);
        }
    }

    private static void holdUntilWindowExists(Field activeHook, Field provider) {
        Object hook = null;
        try {
            long deadline = System.nanoTime() + TIMEOUT_NANOS;
            while ((hook = activeHook.get(null)) == null) {
                if (provider.get(null) != null || System.nanoTime() > deadline) return;
                Thread.sleep(1L);
            }
            activeHook.set(null, null);
            while (!windowExists(provider.get(null)) && System.nanoTime() < deadline) {
                Thread.sleep(10L);
            }
        } catch (Throwable t) {
            LOGGER.warn("Could not keep Sodium's graphics driver workaround active for the early window", t);
        } finally {
            if (hook != null) restore(hook);
        }
    }

    private static boolean windowExists(Object provider) throws ReflectiveOperationException {
        if (provider == null) return false;
        Object window = accessible(provider.getClass(), "window").get(provider);
        return accessible(window.getClass(), "handle").getLong(window) != 0L;
    }

    private static void restore(Object hook) {
        try {
            Method uninstall = hook.getClass().getDeclaredMethod("uninstall");
            uninstall.setAccessible(true);
            uninstall.invoke(hook);
            LOGGER.info("Restored the command line after the early window was created");
        } catch (Throwable t) {
            LOGGER.warn("Could not restore the command line", t);
        }
    }

    private static Field accessible(Class<?> owner, String name) throws NoSuchFieldException {
        Field field = owner.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }
}

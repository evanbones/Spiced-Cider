package com.evandev.spicedcider.bootstrap;

import cpw.mods.jarhandling.JarContents;
import net.neoforged.fml.loading.moddiscovery.ModDiscoverer;
import net.neoforged.neoforgespi.ILaunchContext;
import net.neoforged.neoforgespi.locating.IDependencyLocator;
import net.neoforged.neoforgespi.locating.IDiscoveryPipeline;
import net.neoforged.neoforgespi.locating.IModFile;
import net.neoforged.neoforgespi.locating.IModFileCandidateLocator;
import net.neoforged.neoforgespi.locating.IModFileReader;
import net.neoforged.neoforgespi.locating.ModFileDiscoveryAttributes;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.Field;
import java.util.List;
import java.util.function.UnaryOperator;

public class RoxyStartupPatch implements IModFileCandidateLocator {
    private static final Logger LOGGER = LogManager.getLogger("Cider Core");

    @Override
    public void findCandidates(ILaunchContext context, IDiscoveryPipeline pipeline) {
        try {
            ModDiscoverer discoverer = discoverer(pipeline);
            if (discoverer == null) return;
            replace(discoverer, "modFileReaders", RoxyStartupCache.READER, service -> new Reader((IModFileReader) service));
            replace(discoverer, "dependencyLocators", RoxyStartupCache.LOCATOR, service -> new Locator((IDependencyLocator) service));
        } catch (Throwable t) {
            LOGGER.warn("Could not cache Roxy startup, the game might start a few seconds slower", t);
        }
    }

    private static ModDiscoverer discoverer(IDiscoveryPipeline pipeline) throws IllegalAccessException {
        for (Field field : pipeline.getClass().getDeclaredFields()) {
            if (field.getType() != ModDiscoverer.class) continue;
            field.setAccessible(true);
            return (ModDiscoverer) field.get(pipeline);
        }
        return null;
    }

    private static void replace(ModDiscoverer discoverer, String name, String target, UnaryOperator<Object> wrapper) throws ReflectiveOperationException {
        Field field = ModDiscoverer.class.getDeclaredField(name);
        field.setAccessible(true);
        List<?> services = (List<?>) field.get(discoverer);
        if (services.stream().noneMatch(service -> service.getClass().getName().equals(target))) return;
        field.set(discoverer, services.stream().map(service -> service.getClass().getName().equals(target) ? wrapper.apply(service) : service).toList());
    }

    @Override
    public int getPriority() {
        return HIGHEST_SYSTEM_PRIORITY;
    }

    private record Reader(IModFileReader roxy) implements IModFileReader {
        @Override
        public IModFile read(JarContents jar, ModFileDiscoveryAttributes attributes) {
            return RoxyStartupCache.read(this.roxy, jar, attributes);
        }

        @Override
        public int getPriority() {
            return this.roxy.getPriority();
        }
    }

    private record Locator(IDependencyLocator roxy) implements IDependencyLocator {
        @Override
        public void scanMods(List<IModFile> loadedMods, IDiscoveryPipeline pipeline) {
            RoxyStartupCache.scanMods(this.roxy, loadedMods, pipeline);
        }

        @Override
        public int getPriority() {
            return this.roxy.getPriority();
        }
    }
}

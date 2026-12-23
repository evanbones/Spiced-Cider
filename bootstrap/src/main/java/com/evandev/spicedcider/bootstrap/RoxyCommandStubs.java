package com.evandev.spicedcider.bootstrap;

import cpw.mods.jarhandling.JarContents;
import cpw.mods.jarhandling.SecureJar;
import net.neoforged.fml.loading.moddiscovery.readers.JarModsDotTomlModFileReader;
import net.neoforged.neoforgespi.locating.IDiscoveryPipeline;
import net.neoforged.neoforgespi.locating.IModFile;
import net.neoforged.neoforgespi.locating.ModFileDiscoveryAttributes;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

final class RoxyCommandStubs {
    private static final Logger LOGGER = LogManager.getLogger("Cider Core");
    private static final String STUBS = "/META-INF/jars/roxy-fabric-stubs.jar";
    private static final String COMMANDS = "net/fabricmc/fabric/api/client/command/v2/";

    static void add(Object roxy, List<IModFile> mods, IDiscoveryPipeline pipeline) {
        try {
            if (mods.stream().noneMatch(RoxyCommandStubs::isVoxy) || mods.stream().anyMatch(RoxyCommandStubs::hasCommands)) return;
            try (InputStream stubs = roxy.getClass().getResourceAsStream(STUBS)) {
                if (stubs == null) return;
                Path jar = Files.createTempFile("roxy-command-stubs-", ".jar");
                jar.toFile().deleteOnExit();
                if (!extract(stubs, jar)) return;
                pipeline.addModFile(IModFile.create(SecureJar.from(JarContents.of(jar)), JarModsDotTomlModFileReader::manifestParser,
                        IModFile.Type.GAMELIBRARY, ModFileDiscoveryAttributes.DEFAULT));
            }
        } catch (IOException | RuntimeException e) {
            LOGGER.warn("Could not add the classes Voxy's commands need", e);
        }
    }

    private static boolean extract(InputStream stubs, Path jar) throws IOException {
        boolean found = false;
        try (ZipInputStream input = new ZipInputStream(stubs); ZipOutputStream output = new ZipOutputStream(Files.newOutputStream(jar))) {
            for (ZipEntry entry = input.getNextEntry(); entry != null; entry = input.getNextEntry()) {
                if (entry.isDirectory() || !entry.getName().startsWith(COMMANDS)) continue;
                output.putNextEntry(new ZipEntry(entry.getName()));
                input.transferTo(output);
                output.closeEntry();
                found = true;
            }
        }
        return found;
    }

    private static boolean isVoxy(IModFile mod) {
        return Files.exists(mod.findResource("client.voxy.mixins.json"));
    }

    private static boolean hasCommands(IModFile mod) {
        return Files.exists(mod.findResource(COMMANDS + "ClientCommandManager.class"))
                || nestsCommands(mod.findResource("META-INF/jarjar")) || nestsCommands(mod.findResource("META-INF/jars"));
    }

    private static boolean nestsCommands(Path directory) {
        if (!Files.isDirectory(directory)) return false;
        try (Stream<Path> jars = Files.list(directory)) {
            return jars.map(jar -> jar.getFileName().toString()).anyMatch(name -> name.startsWith("fabric-command-api-v2") || name.startsWith("forgified-fabric-api-"));
        } catch (IOException e) {
            return false;
        }
    }
}

package org.betterx.betternether.config;

import org.betterx.bclib.config.PathConfig;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class BiomeConfigMigrationTest {
    public static void run() throws IOException {
        Path directory = Files.createTempDirectory(FabricLoader.getInstance().getConfigDir(), "betterx-biomes-");
        Path file = directory.resolve("biomes.json");
        String namespace = directory.getFileName().toString();
        var key = "betternether.disabled";
        try {
            Files.writeString(file, """
                    {"betternether": {"disabled": {"enabled [default: true]": false}}}
                    """);
            var config = new PathConfig(namespace, "biomes");
            check(!config.getBoolean(key, "enabled", true), "The old disabled biome must be loaded");
            check(config.getFloat(key, "frequency", 1.0f) == 1.0f && config.getFloat(key, "size", 1.0f) == 1.0f,
                    "Old config files must use neutral multipliers");
            config.setFloat(key, "frequency", 5.0f);
            config.setFloat(key, "size", 2.5f);
            config.saveChanges();

            var reopened = new PathConfig(namespace, "biomes");
            check(!reopened.getBoolean(key, "enabled", true), "Saving must keep the biome disabled");
            check(reopened.getFloat(key, "frequency", 1.0f) == 5.0f && reopened.getFloat(key, "size", 1.0f) == 2.5f,
                    "The saved multipliers must be read back");
        } finally {
            Files.deleteIfExists(file);
            Files.delete(directory);
        }
    }

    private static void check(boolean passed, String message) {
        if (!passed) throw new AssertionError(message);
    }
}

package com.nightaura.flowerpoter.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Loads and saves the persistent JSON configuration file. */
public final class ConfigManager {
    public static final String CONFIG_FILE_NAME = "flower_poter.json";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve(CONFIG_FILE_NAME);

    private ConfigManager() {}

    public static void load(ModConfig config) {
        if (!Files.exists(FILE)) {
            save(config);
            return;
        }
        try {
            ModConfig loaded = GSON.fromJson(Files.readString(FILE), ModConfig.class);
            if (loaded != null) {
                config.enabled = loaded.enabled;
                config.autoPlaceMinecart = loaded.autoPlaceMinecart;
                config.autoSelectHotbar = loaded.autoSelectHotbar;
                config.placementDelayTicks = loaded.placementDelayTicks;
                config.notifyWhenOutOfMinecarts = loaded.notifyWhenOutOfMinecarts;
            }
        } catch (Exception ignored) {
            // Malformed config: keep the current defaults.
        }
        config.sanitize();
    }

    public static void save(ModConfig config) {
        config.sanitize();
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(config));
        } catch (IOException exception) {
            System.err.println("[Flower poter] Could not save config: " + exception.getMessage());
        }
    }
}

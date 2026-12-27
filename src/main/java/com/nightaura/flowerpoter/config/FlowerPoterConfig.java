package com.nightaura.flowerpoter.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class FlowerPoterConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("flower-poter.json");
    private static Data data = new Data();

    private FlowerPoterConfig() {}

    public static void load() {
        if (!Files.exists(FILE)) { save(); return; }
        try {
            Data loaded = GSON.fromJson(Files.readString(FILE), Data.class);
            if (loaded != null) data = loaded;
        } catch (Exception ignored) { data = new Data(); }
        clamp();
    }

    public static void save() {
        clamp();
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(data));
        } catch (IOException exception) {
            System.err.println("[Flower poter] Could not save config: " + exception.getMessage());
        }
    }

    private static void clamp() {
        data.railPlaceCooldownTicks = Math.max(0, Math.min(20, data.railPlaceCooldownTicks));
        data.middleClickCooldownTicks = Math.max(0, Math.min(20, data.middleClickCooldownTicks));
    }

    public static int railPlaceCooldown() { return data.railPlaceCooldownTicks; }
    public static int middleClickCooldown() { return data.middleClickCooldownTicks; }
    public static void setRailPlaceCooldown(int value) { data.railPlaceCooldownTicks = value; }
    public static void setMiddleClickCooldown(int value) { data.middleClickCooldownTicks = value; }

    private static final class Data {
        int railPlaceCooldownTicks = 0;
        int middleClickCooldownTicks = 0;
    }
}

package com.noh123untitled.donutflop;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Persistent client-side settings for DonutFlop. */
public final class DonutFlopConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("donutflop.json");
    private static DonutFlopConfig INSTANCE = new DonutFlopConfig();

    public boolean hudFps = true;
    public boolean hudCps = true;
    public boolean hudKeystrokes = true;
    public boolean hudCoordinates = false;
    public boolean hudArmor = true;
    public boolean visualHitboxes = false;
    public boolean aimTrainerEnabled = true;
    public double mouseSensitivity = 0.5;
    public boolean cameraSmoothing = false;
    public boolean cameraSettingsConfigured = false;
    public int zoomFov = 25;
    public String lastPreset = "Balanced";

    private DonutFlopConfig() {}

    public static DonutFlopConfig get() {
        return INSTANCE;
    }

    public static void load() {
        if (!Files.exists(FILE)) {
            save();
            return;
        }
        try {
            DonutFlopConfig loaded = GSON.fromJson(Files.readString(FILE), DonutFlopConfig.class);
            if (loaded != null) INSTANCE = loaded;
        } catch (Exception exception) {
            System.err.println("[DonutFlop] Could not read config; using defaults: " + exception.getMessage());
        }
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(INSTANCE));
        } catch (IOException exception) {
            System.err.println("[DonutFlop] Could not save config: " + exception.getMessage());
        }
    }
}

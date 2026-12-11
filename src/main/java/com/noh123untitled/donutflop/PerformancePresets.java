package com.noh123untitled.donutflop;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.particle.ParticlesMode;

/** Applies real client video-option changes. No FPS guarantee is implied. */
public final class PerformancePresets {
    private PerformancePresets() {}

    public static void apply(MinecraftClient client, String preset) {
        if (client == null) return;
        GameOptions options = client.options;
        switch (preset) {
            case "Potato" -> {
                options.getViewDistance().setValue(4);
                options.getSimulationDistance().setValue(4);
                options.getEntityDistanceScaling().setValue(0.5);
                options.getParticles().setValue(ParticlesMode.MINIMAL);
                options.getBiomeBlendRadius().setValue(0);
                options.getEnableVsync().setValue(false);
            }
            case "Low" -> {
                options.getViewDistance().setValue(6);
                options.getSimulationDistance().setValue(5);
                options.getEntityDistanceScaling().setValue(0.65);
                options.getParticles().setValue(ParticlesMode.DECREASED);
                options.getBiomeBlendRadius().setValue(0);
                options.getEnableVsync().setValue(false);
            }
            case "Balanced" -> {
                options.getViewDistance().setValue(8);
                options.getSimulationDistance().setValue(6);
                options.getEntityDistanceScaling().setValue(0.8);
                options.getParticles().setValue(ParticlesMode.DECREASED);
                options.getBiomeBlendRadius().setValue(2);
                options.getEnableVsync().setValue(false);
            }
            case "High" -> {
                options.getViewDistance().setValue(12);
                options.getSimulationDistance().setValue(8);
                options.getEntityDistanceScaling().setValue(1.0);
                options.getParticles().setValue(ParticlesMode.ALL);
                options.getBiomeBlendRadius().setValue(3);
                options.getEnableVsync().setValue(true);
            }
            default -> { return; }
        }
        DonutFlopConfig.get().lastPreset = preset;
        DonutFlopConfig.save();
        options.write();
    }
}

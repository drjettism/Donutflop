package com.noh123untitled.donutflop;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class DonutFlopScreen extends Screen {
    private static final int PANEL_W = 560;
    private static final int PANEL_H = 380;
    private static final String[] TABS = {"DASHBOARD", "PERFORMANCE", "VISUALS", "CAMERA", "HUD"};

    private long openedAt;
    private int selectedTab;
    private int panelX = -1;
    private int panelY = -1;
    private boolean draggingPanel;
    private int activeSlider;

    public DonutFlopScreen() {
        super(Text.literal("DonutFlop"));
    }

    @Override
    protected void init() {
        openedAt = System.currentTimeMillis();
        if (panelX < 0) {
            panelX = (width - PANEL_W) / 2;
            panelY = (height - PANEL_H) / 2;
        }
        clampPanel();
    }

    private void clampPanel() {
        panelX = Math.max(4, Math.min(panelX, Math.max(4, width - PANEL_W - 4)));
        panelY = Math.max(4, Math.min(panelY, Math.max(4, height - PANEL_H - 4)));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderWaterBackdrop(context);
        int x = panelX;
        int y = panelY;
        context.fill(x, y, x + PANEL_W, y + PANEL_H, 0xEF08110D);
        context.fill(x, y, x + PANEL_W, y + 3, 0xFF22D879);
        context.fill(x, y, x + 2, y + PANEL_H, 0xFF167A4A);
        context.fill(x + PANEL_W - 2, y, x + PANEL_W, y + PANEL_H, 0xFF167A4A);
        context.fill(x, y + PANEL_H - 2, x + PANEL_W, y + PANEL_H, 0xFF167A4A);

        context.drawTextWithShadow(textRenderer, Text.literal("DONUTFLOP"), x + 18, y + 13, 0xFF55F29A);
        context.drawTextWithShadow(textRenderer, Text.literal("FABRIC CLIENT  •  1.21.11  •  RIGHT SHIFT"),
                x + 19, y + 29, 0xFF9BBBA8);
        context.drawTextWithShadow(textRenderer, Text.literal("● CLIENT SIDE"), x + PANEL_W - 92, y + 17, 0xFF55F29A);

        int tabY = y + 54;
        for (int i = 0; i < TABS.length; i++) {
            int tx = x + 14 + i * 106;
            boolean active = selectedTab == i;
            context.fill(tx, tabY, tx + 100, tabY + 24, active ? 0xFF155D3A : 0xFF17221C);
            context.drawCenteredTextWithShadow(textRenderer, Text.literal(TABS[i]), tx + 50, tabY + 8,
                    active ? 0xFF7CFFB1 : 0xFFB6C8BC);
        }

        int contentY = y + 96;
        switch (selectedTab) {
            case 0 -> renderDashboard(context, x, contentY);
            case 1 -> renderPerformance(context, x, contentY);
            case 2 -> renderVisuals(context, x, contentY);
            case 3 -> renderCamera(context, x, contentY);
            case 4 -> renderHudSettings(context, x, contentY);
            default -> { }
        }

        context.drawTextWithShadow(textRenderer,
                Text.literal("Drag the top bar to move  •  Click controls to change  •  ESC to close"),
                x + 18, y + PANEL_H - 20, 0xFF91A99A);
        super.render(context, mouseX, mouseY, delta);
    }

    private void renderDashboard(DrawContext c, int x, int y) {
        heading(c, x + 20, y, "WELCOME BACK");
        line(c, x + 20, y + 25, "DonutFlop is a client-side HUD, camera and practice toolkit.");
        line(c, x + 20, y + 45, "Your settings are saved in config/donutflop.json.");
        line(c, x + 20, y + 65, "Performance presets change Minecraft's actual video options.");
        button(c, x + 20, y + 104, 220, 28, "OPEN LOCAL AIM TRAINER");
        line(c, x + 20, y + 150, "Practice screen only: no entities, server interaction or combat automation.");
    }

    private void renderPerformance(DrawContext c, int x, int y) {
        heading(c, x + 20, y, "PERFORMANCE CENTER");
        line(c, x + 20, y + 22, "Choose a preset to apply render, simulation, entity, particle, biome and VSync settings.");
        String[] presets = {"Potato", "Low", "Balanced", "High"};
        for (int i = 0; i < presets.length; i++) {
            int bx = x + 20 + i * 128;
            button(c, bx, y + 62, 116, 30, presets[i].equals(DonutFlopConfig.get().lastPreset)
                    ? "✓ " + presets[i] : presets[i]);
        }
        line(c, x + 20, y + 118, "Current preset: " + DonutFlopConfig.get().lastPreset);
        line(c, x + 20, y + 140, "Potato: 4/4 chunks • Low: 6/5 • Balanced: 8/6 • High: 12/8");
        line(c, x + 20, y + 162, "Presets are starting points; actual performance depends on your PC and world.");
    }

    private void renderVisuals(DrawContext c, int x, int y) {
        heading(c, x + 20, y, "VISUAL TOOLS");
        toggleRow(c, x + 20, y + 30, "Entity hitbox outlines (visual only)", DonutFlopConfig.get().visualHitboxes);
        toggleRow(c, x + 20, y + 64, "Enable local aim trainer", DonutFlopConfig.get().aimTrainerEnabled);
        button(c, x + 20, y + 112, 220, 28, "OPEN AIM TRAINER");
        line(c, x + 20, y + 158, "Hitbox outlines use the vanilla client renderer; they do not alter server hitboxes.");
    }

    private void renderCamera(DrawContext c, int x, int y) {
        heading(c, x + 20, y, "CAMERA SETTINGS");
        line(c, x + 20, y + 30, "Mouse sensitivity: " + String.format("%.2f", DonutFlopConfig.get().mouseSensitivity));
        slider(c, x + 20, y + 52, 300, (int) (DonutFlopConfig.get().mouseSensitivity * 100), 0, 100, 1);
        line(c, x + 20, y + 100, "Zoom FOV: " + DonutFlopConfig.get().zoomFov + "°  (hold C to zoom)");
        slider(c, x + 20, y + 122, 300, DonutFlopConfig.get().zoomFov, 10, 50, 2);
        toggleRow(c, x + 20, y + 174, "Minecraft smooth camera", DonutFlopConfig.get().cameraSmoothing);
        line(c, x + 20, y + 208, "Sensitivity and smooth camera apply to Minecraft options. Zoom restores your FOV.");
    }

    private void renderHudSettings(DrawContext c, int x, int y) {
        heading(c, x + 20, y, "HUD ELEMENTS");
        DonutFlopConfig cfg = DonutFlopConfig.get();
        toggleRow(c, x + 20, y + 28, "FPS counter", cfg.hudFps);
        toggleRow(c, x + 20, y + 58, "CPS counter", cfg.hudCps);
        toggleRow(c, x + 20, y + 88, "Keystrokes", cfg.hudKeystrokes);
        toggleRow(c, x + 20, y + 118, "Coordinates", cfg.hudCoordinates);
        toggleRow(c, x + 20, y + 148, "Armor icons", cfg.hudArmor);
    }

    private void renderWaterBackdrop(DrawContext context) {
        context.fill(0, 0, width, height, 0xFF030807);
        double time = (System.currentTimeMillis() - openedAt) / 700.0;
        for (int band = 0; band < 18; band++) {
            int baseY = (int) (height * (band + 1) / 19.0);
            for (int px = 0; px < width; px += 5) {
                double wave = Math.sin(px * 0.018 + time + band * 0.43)
                        + Math.sin(px * 0.009 - time * 0.7 + band);
                int py = baseY + (int) (wave * 5.0);
                int alpha = 18 + (int) ((Math.sin(time + band) + 1) * 12);
                context.fill(px, py, px + 6, py + 2, (alpha << 24) | 0x0019A85F);
            }
        }
    }

    private void heading(DrawContext c, int x, int y, String value) {
        c.drawTextWithShadow(textRenderer, Text.literal(value), x, y, 0xFF55F29A);
    }

    private void line(DrawContext c, int x, int y, String value) {
        c.drawTextWithShadow(textRenderer, Text.literal(value), x, y, 0xFFD5E5DA);
    }

    private void toggleRow(DrawContext c, int x, int y, String label, boolean enabled) {
        c.fill(x, y - 4, x + 440, y + 19, 0x99131F18);
        c.drawTextWithShadow(textRenderer, Text.literal(label), x + 8, y + 3, 0xFFE0EEE5);
        c.drawTextWithShadow(textRenderer, Text.literal(enabled ? "[ON]" : "[OFF]"),
                x + 395, y + 3, enabled ? 0xFF55F29A : 0xFF9A9A9A);
    }

    private void button(DrawContext c, int x, int y, int w, int h, String label) {
        c.fill(x, y, x + w, y + h, 0xFF155D3A);
        c.fill(x, y, x + w, y + 1, 0xFF55F29A);
        c.drawCenteredTextWithShadow(textRenderer, Text.literal(label), x + w / 2, y + 10, 0xFFE9FFF1);
    }

    private void slider(DrawContext c, int x, int y, int w, int value, int min, int max, int id) {
        c.fill(x, y, x + w, y + 4, 0xFF24362B);
        int knob = x + (int) ((value - min) / (double) (max - min) * w);
        c.fill(x, y, knob, y + 4, 0xFF22D879);
        c.fill(knob - 3, y - 3, knob + 4, y + 8, 0xFFB9FFD0);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() != GLFW.GLFW_MOUSE_BUTTON_1) return super.mouseClicked(click, doubled);
        double mx = click.x();
        double my = click.y();
        int x = panelX;
        int y = panelY;

        if (inside(mx, my, x, y, PANEL_W, 44)) {
            draggingPanel = true;
            return true;
        }
        if (inside(mx, my, x + 14, y + 54, 520, 24)) {
            int tab = (int) ((mx - (x + 14)) / 106);
            if (tab >= 0 && tab < TABS.length) selectedTab = tab;
            return true;
        }

        int cy = y + 96;
        DonutFlopConfig cfg = DonutFlopConfig.get();
        if (selectedTab == 0 && inside(mx, my, x + 20, cy + 104, 220, 28)) {
            if (cfg.aimTrainerEnabled) client.setScreen(new AimTrainerScreen());
            return true;
        }
        if (selectedTab == 1 && my >= cy + 62 && my <= cy + 92 && mx >= x + 20 && mx < x + 20 + 3 * 128 + 116) {
            int index = (int) ((mx - (x + 20)) / 128);
            String[] names = {"Potato", "Low", "Balanced", "High"};
            PerformancePresets.apply(MinecraftClient.getInstance(), names[index]);
            return true;
        }
        if (selectedTab == 2) {
            if (inside(mx, my, x + 20, cy + 26, 440, 26)) {
                cfg.visualHitboxes = !cfg.visualHitboxes;
                MinecraftClient.getInstance().getEntityRenderDispatcher().setRenderHitboxes(cfg.visualHitboxes);
                DonutFlopConfig.save();
                return true;
            }
            if (inside(mx, my, x + 20, cy + 60, 440, 26)) {
                cfg.aimTrainerEnabled = !cfg.aimTrainerEnabled;
                DonutFlopConfig.save();
                return true;
            }
            if (inside(mx, my, x + 20, cy + 112, 220, 28) && cfg.aimTrainerEnabled) {
                client.setScreen(new AimTrainerScreen());
                return true;
            }
        }
        if (selectedTab == 3) {
            if (inside(mx, my, x + 20, cy + 170, 440, 26)) {
                cfg.cameraSmoothing = !cfg.cameraSmoothing;
                cfg.cameraSettingsConfigured = true;
                DonutFlopClient.applyCameraSettings(MinecraftClient.getInstance());
                DonutFlopConfig.save();
                return true;
            }
            if (inside(mx, my, x + 20, cy + 48, 300, 14)) {
                activeSlider = 1;
                updateSlider(mx, 1);
                return true;
            }
            if (inside(mx, my, x + 20, cy + 118, 300, 14)) {
                activeSlider = 2;
                updateSlider(mx, 2);
                return true;
            }
        }
        if (selectedTab == 4) {
            int[] rows = {28, 58, 88, 118, 148};
            for (int i = 0; i < rows.length; i++) {
                if (inside(mx, my, x + 20, cy + rows[i] - 4, 440, 23)) {
                    switch (i) {
                        case 0 -> cfg.hudFps = !cfg.hudFps;
                        case 1 -> cfg.hudCps = !cfg.hudCps;
                        case 2 -> cfg.hudKeystrokes = !cfg.hudKeystrokes;
                        case 3 -> cfg.hudCoordinates = !cfg.hudCoordinates;
                        case 4 -> cfg.hudArmor = !cfg.hudArmor;
                    }
                    DonutFlopConfig.save();
                    return true;
                }
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (draggingPanel) {
            panelX += (int) Math.round(offsetX);
            panelY += (int) Math.round(offsetY);
            clampPanel();
            return true;
        }
        if (activeSlider != 0) {
            updateSlider(click.x(), activeSlider);
            return true;
        }
        return super.mouseDragged(click, offsetX, offsetY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        draggingPanel = false;
        activeSlider = 0;
        return super.mouseReleased(click);
    }

    private void updateSlider(double mouseX, int sliderId) {
        double progress = Math.max(0.0, Math.min(1.0, (mouseX - (panelX + 20)) / 300.0));
        DonutFlopConfig cfg = DonutFlopConfig.get();
        if (sliderId == 1) {
            cfg.mouseSensitivity = Math.round(progress * 100.0) / 100.0;
            cfg.cameraSettingsConfigured = true;
            DonutFlopClient.applyCameraSettings(MinecraftClient.getInstance());
        } else {
            cfg.zoomFov = 10 + (int) Math.round(progress * 40.0);
        }
        DonutFlopConfig.save();
    }

    private boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}

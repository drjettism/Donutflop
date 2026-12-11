package com.noh123untitled.donutflop;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.Click;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import org.lwjgl.glfw.GLFW;

/** A self-contained target-click practice screen. It does not interact with game entities. */
public final class AimTrainerScreen extends Screen {
    private int score;
    private int misses;
    private long startedAt = Util.getMeasuringTimeMs();
    private double targetX;
    private double targetY;

    public AimTrainerScreen() {
        super(Text.literal("DonutFlop Aim Trainer — Local Practice"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xFF050B08);
        long elapsed = (Util.getMeasuringTimeMs() - startedAt) / 1000L;
        double t = Util.getMeasuringTimeMs() / 700.0;
        targetX = width * 0.5 + Math.sin(t) * Math.max(30, width * 0.30);
        targetY = height * 0.52 + Math.cos(t * 1.37) * Math.max(25, height * 0.22);
        context.drawTextWithShadow(textRenderer, Text.literal("LOCAL AIM TRAINER"), 14, 14, 0xFF55F29A);
        context.drawTextWithShadow(textRenderer, Text.literal("Score: " + score + "   Misses: " + misses + "   Time: " + elapsed + "s"),
                14, 30, 0xFFE4F4E9);
        drawTarget(context, (int) targetX, (int) targetY);
        context.drawTextWithShadow(textRenderer, Text.literal("Click the moving target. ESC to return."),
                14, height - 22, 0xFF91A99A);
        super.render(context, mouseX, mouseY, delta);
    }

    private void drawTarget(DrawContext context, int cx, int cy) {
        for (int y = -12; y <= 12; y += 2) {
            for (int x = -12; x <= 12; x += 2) {
                if (x * x + y * y <= 144) {
                    context.fill(cx + x, cy + y, cx + x + 2, cy + y + 2,
                            x * x + y * y < 49 ? 0xFFFFF4D6 : 0xFF22D879);
                }
            }
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() == GLFW.GLFW_MOUSE_BUTTON_1) {
            double dx = click.x() - targetX;
            double dy = click.y() - targetY;
            if (dx * dx + dy * dy <= 144) score++;
            else misses++;
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}

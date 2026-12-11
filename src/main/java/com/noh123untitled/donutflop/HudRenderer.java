package com.noh123untitled.donutflop;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.Deque;

/** HUD renderer using Fabric's 1.21.11 HudElementRegistry API. */
public final class HudRenderer {
    private static final Deque<Long> LEFT_CLICKS = new ArrayDeque<>();
    private static boolean wasLeftDown;

    private HudRenderer() {}

    public static void render(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.options.hudHidden) return;
        updateCps(client);
        DonutFlopConfig cfg = DonutFlopConfig.get();
        int y = 8;
        if (cfg.hudFps) y = drawLine(context, "FPS: " + client.getCurrentFps(), 8, y);
        if (cfg.hudCps) y = drawLine(context, "CPS: " + LEFT_CLICKS.size(), 8, y);
        if (cfg.hudCoordinates) {
            y = drawLine(context, String.format("XYZ: %.1f / %.1f / %.1f",
                    client.player.getX(), client.player.getY(), client.player.getZ()), 8, y);
        }
        if (cfg.hudKeystrokes) drawKeystrokes(context, client);
        if (cfg.hudArmor) drawArmor(context, client);
    }

    private static void updateCps(MinecraftClient client) {
        long now = System.currentTimeMillis();
        boolean down = GLFW.glfwGetMouseButton(client.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT)
                == GLFW.GLFW_PRESS;
        if (down && !wasLeftDown) LEFT_CLICKS.addLast(now);
        wasLeftDown = down;
        while (!LEFT_CLICKS.isEmpty() && now - LEFT_CLICKS.peekFirst() > 1000L) LEFT_CLICKS.removeFirst();
    }

    private static int drawLine(DrawContext context, String value, int x, int y) {
        context.fill(x - 3, y - 2, x + 112, y + 11, 0x99040B08);
        context.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, value, x, y, 0xFF72F5A7);
        return y + 15;
    }

    private static void drawKeystrokes(DrawContext context, MinecraftClient client) {
        int x = 8;
        int y = client.getWindow().getScaledHeight() - 64;
        drawKey(context, "W", x + 22, y, client.options.forwardKey.isPressed());
        drawKey(context, "A", x, y + 20, client.options.leftKey.isPressed());
        drawKey(context, "S", x + 22, y + 20, client.options.backKey.isPressed());
        drawKey(context, "D", x + 44, y + 20, client.options.rightKey.isPressed());
        drawKey(context, "JUMP", x + 66, y + 20, client.options.jumpKey.isPressed());
    }

    private static void drawKey(DrawContext context, String label, int x, int y, boolean pressed) {
        context.fill(x, y, x + (label.equals("JUMP") ? 42 : 20), y + 18,
                pressed ? 0xDD167A49 : 0xBB101A14);
        context.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, Text.literal(label),
                x + (label.equals("JUMP") ? 21 : 10), y + 5, 0xFFE8FFF0);
    }

    private static void drawArmor(DrawContext context, MinecraftClient client) {
        int x = client.getWindow().getScaledWidth() - 80;
        int y = client.getWindow().getScaledHeight() - 24;
        EquipmentSlot[] slots = {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};
        for (int i = 0; i < slots.length; i++) {
            ItemStack stack = client.player.getEquippedStack(slots[i]);
            if (!stack.isEmpty()) context.drawItem(stack, x + i * 18, y);
        }
    }
}

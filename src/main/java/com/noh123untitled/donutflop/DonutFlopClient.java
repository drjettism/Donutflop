package com.noh123untitled.donutflop;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public final class DonutFlopClient implements ClientModInitializer {
    public static final String MOD_ID = "donutflop";
    private static KeyBinding openGuiKey;
    private static KeyBinding zoomKey;
    private static boolean zooming;
    private static int previousFov = 70;
    private static boolean cameraSettingsApplied;

    @Override
    public void onInitializeClient() {
        DonutFlopConfig.load();
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.donutflop.open_gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.donutflop.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, category));

        HudElementRegistry.addLast(Identifier.of(MOD_ID, "client_hud"), HudRenderer::render);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.wasPressed()) {
                if (client.currentScreen instanceof DonutFlopScreen) client.setScreen(null);
                else if (client.currentScreen == null) client.setScreen(new DonutFlopScreen());
            }

            boolean shouldZoom = zoomKey.isPressed() && client.currentScreen == null && client.player != null;
            if (shouldZoom && !zooming) {
                previousFov = client.options.getFov().getValue();
                zooming = true;
            }
            if (shouldZoom) {
                client.options.getFov().setValue(DonutFlopConfig.get().zoomFov);
            } else if (zooming) {
                client.options.getFov().setValue(previousFov);
                zooming = false;
            }

            if (client.player != null && DonutFlopConfig.get().cameraSettingsConfigured && !cameraSettingsApplied) {
                applyCameraSettings(client);
                cameraSettingsApplied = true;
            }

            if (client.player != null) {
                client.getEntityRenderDispatcher().setRenderHitboxes(DonutFlopConfig.get().visualHitboxes);
            }
        });
    }

    public static void applyCameraSettings(MinecraftClient client) {
        if (client != null) {
            client.options.getMouseSensitivity().setValue(DonutFlopConfig.get().mouseSensitivity);
            client.options.smoothCameraEnabled = DonutFlopConfig.get().cameraSmoothing;
            client.options.write();
        }
    }
}

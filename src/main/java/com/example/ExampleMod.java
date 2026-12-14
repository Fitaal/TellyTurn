package com.example;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class ExampleMod implements ClientModInitializer {
    private static KeyBinding holdBridgeKey;
    private boolean wasPressed = false;
    private boolean isTurnedBack = false;
    private float baseYaw = 0.0f;
    private float basePitch = 0.0f;
    private int airTicks = 0;

    @Override
    public void onInitializeClient() {
        holdBridgeKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.tellyturn.hold",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_J,
                "category.tellyturn"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) return;

            if (holdBridgeKey.isPressed()) {
                if (!wasPressed) {
                    wasPressed = true;
                    isTurnedBack = false;
                    airTicks = 0;
                    baseYaw = client.player.getYaw();
                    basePitch = client.player.getPitch();
                }
                handleBridgeCycle(client);
            } else if (wasPressed) {
                resetState(client);
            }
        });
    }

    private void handleBridgeCycle(MinecraftClient client) {
        if (client.player.isOnGround()) {
            airTicks = 0;
            if (isTurnedBack) {
                client.player.setYaw(baseYaw);
                client.player.setPitch(basePitch);
                isTurnedBack = false;
            }
            client.options.backKey.setPressed(false);
            client.options.forwardKey.setPressed(true);
            client.player.setSprinting(true);
            client.options.jumpKey.setPressed(true);
        } else {
            client.options.jumpKey.setPressed(false);
            airTicks++;

            if (airTicks == 3 && !isTurnedBack) {
                client.player.setYaw(baseYaw + 180.0f);
                client.player.setPitch(78.0f);
                isTurnedBack = true;
                client.options.forwardKey.setPressed(false);
                client.options.backKey.setPressed(true);
            }

            if (airTicks >= 10 && isTurnedBack) {
                client.player.setYaw(baseYaw);
                client.player.setPitch(basePitch);
                isTurnedBack = false;
                client.options.backKey.setPressed(false);
                client.options.forwardKey.setPressed(true);
            }
        }
    }

    private void resetState(MinecraftClient client) {
        wasPressed = false;
        if (isTurnedBack && client.player != null) {
            client.player.setYaw(baseYaw);
            client.player.setPitch(basePitch);
            isTurnedBack = false;
        }
        client.options.forwardKey.setPressed(false);
        client.options.backKey.setPressed(false);
        client.options.jumpKey.setPressed(false);
    }
}

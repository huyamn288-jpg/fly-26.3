package com.example.flyspeed;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.Locale;

/** Minecraft 26.3 version (uses Mojang's official names, the game is no longer obfuscated). */
public class FlySpeedClient implements ClientModInitializer {
    private static final float VANILLA_SPEED = 0.05f;

    // standard keyboard key codes (same numbers as GLFW)
    private static final int KEY_LEFT_BRACKET = 91;   // [
    private static final int KEY_BACKSLASH = 92;      // \
    private static final int KEY_RIGHT_BRACKET = 93;  // ]

    private static FlySpeedConfig config;
    private static KeyMapping speedUp;
    private static KeyMapping speedDown;
    private static KeyMapping reset;

    @Override
    public void onInitializeClient() {
        config = FlySpeedConfig.load();

        KeyMapping.Category category =
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath("flyspeed", "main"));

        speedUp = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.flyspeed.up", InputConstants.Type.KEYBOARD, KEY_RIGHT_BRACKET, category));
        speedDown = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.flyspeed.down", InputConstants.Type.KEYBOARD, KEY_LEFT_BRACKET, category));
        reset = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.flyspeed.reset", InputConstants.Type.KEYBOARD, KEY_BACKSLASH, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            boolean changed = false;
            while (speedUp.consumeClick()) {
                config.multiplier += config.step;
                changed = true;
            }
            while (speedDown.consumeClick()) {
                config.multiplier -= config.step;
                changed = true;
            }
            while (reset.consumeClick()) {
                config.multiplier = 1.0f;
                changed = true;
            }

            if (changed) {
                config.clampSpeed();
                config.save();
                announce(client);
            }

            // applied every tick: the game resets it on respawn / game mode change
            client.player.getAbilities().setFlyingSpeed(VANILLA_SPEED * config.multiplier);
        });
    }

    private static void announce(Minecraft client) {
        client.player.sendSystemMessage(
                Component.literal(String.format(Locale.ROOT, "Fly speed: %.1fx", config.multiplier)));
    }
}

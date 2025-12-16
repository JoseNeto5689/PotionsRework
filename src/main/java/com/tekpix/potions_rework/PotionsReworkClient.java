package com.tekpix.potions_rework;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

import java.util.Objects;

public class PotionsReworkClient implements ClientModInitializer {

    /* ===================== DOUBLE JUMP ===================== */
    private int jumpCount = 0;
    private boolean wasJumpPressed = false;

    /* ===================== DASH ===================== */
    private static KeyBinding dashKey;
    private boolean wasDashPressed = false;
    private int dashCooldown = 0; // ticks

    @Override
    public void onInitializeClient() {

        /* ---------- Keybind do Dash (R) ---------- */
        dashKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding(
                        "key.potions_rework.dash",
                        InputUtil.Type.KEYSYM,
                        GLFW.GLFW_KEY_R,
                        KeyBinding.Category.MOVEMENT
                )
        );

        /* ---------- Tick Client ---------- */
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            PlayerEntity player = client.player;

            /* ===================== DOUBLE JUMP ===================== */

            boolean hasJumpBoostII =
                    player.hasStatusEffect(StatusEffects.JUMP_BOOST) &&
                            Objects.requireNonNull(player.getStatusEffect(StatusEffects.JUMP_BOOST)).getAmplifier() >= 1;

            // Reset ao tocar no chão ou perder a poção
            if (player.isOnGround() || !hasJumpBoostII) {
                jumpCount = 0;
            }

            boolean jumpPressed = client.options.jumpKey.isPressed();

            if (jumpPressed && !wasJumpPressed && hasJumpBoostII) {
                jumpCount++;

                if (jumpCount == 2 && !player.isOnGround()) {
                    player.setVelocity(
                            player.getVelocity().x,
                            0.6,
                            player.getVelocity().z
                    );
                }
            }

            wasJumpPressed = jumpPressed;

            /* ===================== DASH ===================== */

            boolean hasSpeedII =
                    player.hasStatusEffect(StatusEffects.SPEED) &&
                            Objects.requireNonNull(player.getStatusEffect(StatusEffects.SPEED)).getAmplifier() >= 1;

            boolean dashPressed = dashKey.isPressed();

            // Cooldown
            if (dashCooldown > 0) {
                dashCooldown--;
            }

            if (dashPressed && !wasDashPressed && dashCooldown == 0 && hasSpeedII) {

                Vec3d lookVec = player.getRotationVec(1.0F);
                double dashStrength = 1.2;

                player.addVelocity(
                        lookVec.x * dashStrength,
                        0.1,
                        lookVec.z * dashStrength
                );

                dashCooldown = 20; // 1 segundo
            }

            wasDashPressed = dashPressed;
        });
    }
}

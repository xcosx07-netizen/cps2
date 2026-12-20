package com.example.cpsmod.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

import java.util.ArrayDeque;
import java.util.Deque;

public class CpstestClient implements ClientModInitializer {
    private static final Deque<Long> clicks = new ArrayDeque<>();
    private static boolean lastAttackPressed = false;

    public static void recordClick() {
        clicks.addLast(System.currentTimeMillis());
    }

    public static int getRealCps() {
        long now = System.currentTimeMillis();
        while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000L) {
            clicks.removeFirst();
        }
        return clicks.size();
    }

    @Override
    public void onInitializeClient() {
        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("cpstest", "cps_display"),
                CpstestClient::extract
        );
    }

    private static void extract(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.options.hideGui) return;

        boolean attackPressed = client.options.keyAttack.isDown();
        if (attackPressed && !lastAttackPressed) {
            recordClick();
        }
        lastAttackPressed = attackPressed;

        int realCps = getRealCps();
        String mode;
        int displayCps;

        if (realCps >= 12) {
            mode = "Butterfly";
            displayCps = 15;
        } else {
            mode = "Jitter";
            displayCps = 10;
        }

        String text = "CPS: " + displayCps + " (" + mode + ")";
        graphics.text(client.font, text, 10, 10, 0xFFFFFFFF, true);
    }
}

package com.example.autominer;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public class HudOverlay {
    public static void register() {
        HudRenderCallback.EVENT.register((GuiGraphics g, var tickDelta) -> {
            if (!AutoMinerMod.CONFIG.showHud) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.options.hideGui) return;

            TaskManager tm = AutoMinerMod.TASKS;
            int x = 8;
            int y = 8;
            g.drawString(mc.font, "§6[AutoMiner] §f" + AutoMinerMod.CONFIG.activeGoal, x, y, 0xFFFFFF, true);
            g.drawString(mc.font, "State: §e" + tm.status, x, y + 10, 0xFFFFFF, true);
            g.drawString(mc.font, "Diamonds: §b" + tm.diamondCount + " / " + AutoMinerMod.CONFIG.targetDiamonds, x, y + 20, 0xFFFFFF, true);
            g.drawString(mc.font, "Nearby Players: " + (tm.nearbyPlayers > 0 ? "§c" : "§a") + tm.nearbyPlayers, x, y + 30, 0xFFFFFF, true);
        });
    }
}

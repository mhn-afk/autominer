package com.example.autominer;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public class AutoMinerMod implements ClientModInitializer {
    public static final AutoMinerConfig CONFIG = new AutoMinerConfig();
    public static final TaskManager TASKS = new TaskManager();

    private static KeyMapping openGuiKey;
    private static KeyMapping toggleKey;
    private static KeyMapping emergencyStopKey;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("autominer", "general"));

        openGuiKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.autominer.open_gui", InputConstants.Type.KEYBOARD, InputConstants.KEY_K, category));
        toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.autominer.toggle", InputConstants.Type.KEYBOARD, InputConstants.KEY_J, category));
        emergencyStopKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.autominer.stop", InputConstants.Type.KEYBOARD, InputConstants.KEY_P, category));

        HudOverlay.register();

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (openGuiKey.consumeClick()) {
                if (mc.gui != null) {
                    mc.gui.setScreen(new AutoMinerScreen());
                }
            }
            while (toggleKey.consumeClick()) {
                TASKS.toggle(CONFIG);
            }
            while (emergencyStopKey.consumeClick()) {
                TASKS.stopAll();
            }
            TASKS.tick(mc, CONFIG);
        });
    }
}

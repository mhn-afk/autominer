package com.example.autominer;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class AutoMinerMod implements ClientModInitializer {
    public static final AutoMinerConfig CONFIG = new AutoMinerConfig();
    public static final TaskManager TASKS = new TaskManager();

    private static KeyMapping openGuiKey;
    private static KeyMapping toggleKey;
    private static KeyMapping emergencyStopKey;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                net.minecraft.resources.Identifier.fromNamespaceAndPath("autominer", "general"));

        openGuiKey = KeyMappingHelper.registerKeyBinding(new KeyMapping(
                "key.autominer.open_gui", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, category));
        toggleKey = KeyMappingHelper.registerKeyBinding(new KeyMapping(
                "key.autominer.toggle", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, category));
        emergencyStopKey = KeyMappingHelper.registerKeyBinding(new KeyMapping(
                "key.autominer.stop", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_P, category));

        HudOverlay.register();

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (openGuiKey.consumeClick()) {
                mc.setScreen(new AutoMinerScreen());
            }
            if (toggleKey.consumeClick()) {
                TASKS.toggle(CONFIG);
            }
            if (emergencyStopKey.consumeClick()) {
                TASKS.stopAll();
            }
            TASKS.tick(mc, CONFIG);
        });
    }
}

package com.example.autominer;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class AutoMinerMod implements ClientModInitializer {
    public static final AutoMinerConfig CONFIG = new AutoMinerConfig();
    public static final TaskManager TASKS = new TaskManager();

    @Override
    public void onInitializeClient() {
        HudOverlay.register();

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            TASKS.tick(mc, CONFIG);
        });
    }
}

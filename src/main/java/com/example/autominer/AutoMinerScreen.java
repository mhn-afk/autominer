package com.example.autominer;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class AutoMinerScreen extends Screen {
    private static int activeTab = 0;
    private static final String[] TABS = {"Tasks", "Mining", "Crafting", "Safety", "HUD"};

    public AutoMinerScreen() {
        super(Component.literal("AutoMiner Control Panel"));
    }

    @Override
    protected void init() {
        AutoMinerConfig cfg = AutoMinerMod.CONFIG;
        TaskManager tm = AutoMinerMod.TASKS;

        int centerX = this.width / 2;
        int topY = 28;
        int tabWidth = 76;
        int totalTabW = TABS.length * (tabWidth + 4);
        int startX = centerX - totalTabW / 2;

        for (int i = 0; i < TABS.length; i++) {
            final int idx = i;
            String label = (i == activeTab ? "§e[" + TABS[i] + "]" : TABS[i]);
            addRenderableWidget(Button.builder(Component.literal(label), b -> {
                activeTab = idx;
                this.rebuildWidgets();
            }).bounds(startX + i * (tabWidth + 4), topY, tabWidth, 20).build());
        }

        int y = 70;
        int bx = centerX - 110;

        switch (activeTab) {
            case 0 -> {
                addRenderableWidget(Button.builder(Component.literal("Preset: Full Diamond Armor (24)"), b -> {
                    cfg.activeGoal = "Full Diamond Armor";
                    cfg.targetDiamonds = 24;
                }).bounds(bx, y, 220, 20).build());
                addRenderableWidget(Button.builder(Component.literal("Preset: Diamond Pickaxe + Armor (27)"), b -> {
                    cfg.activeGoal = "Diamond Armor + Pickaxe";
                    cfg.targetDiamonds = 27;
                }).bounds(bx, y + 26, 220, 20).build());
                addRenderableWidget(Button.builder(Component.literal("Preset: Iron Gear Rush"), b -> {
                    cfg.activeGoal = "Iron Gear Rush";
                    cfg.targetIron = true;
                }).bounds(bx, y + 52, 220, 20).build());
            }
            case 1 -> {
                addRenderableWidget(Button.builder(Component.literal("Direct Ore Path: " + onOff(cfg.directOrePath)), b -> {
                    cfg.directOrePath = !cfg.directOrePath;
                    b.setMessage(Component.literal("Direct Ore Path: " + onOff(cfg.directOrePath)));
                }).bounds(bx, y, 220, 20).build());
                addRenderableWidget(Button.builder(Component.literal("Radius: " + cfg.proximityRadius + " blocks"), b -> {
                    cfg.proximityRadius = cfg.proximityRadius >= 128 ? 16 : cfg.proximityRadius + 16;
                    b.setMessage(Component.literal("Radius: " + cfg.proximityRadius + " blocks"));
                }).bounds(bx, y + 26, 220, 20).build());
                addRenderableWidget(Button.builder(Component.literal("On Player Near: " + cfg.onPlayerNearby.label), b -> {
                    AutoMinerConfig.ProximityAction[] vals = AutoMinerConfig.ProximityAction.values();
                    cfg.onPlayerNearby = vals[(cfg.onPlayerNearby.ordinal() + 1) % vals.length];
                    b.setMessage(Component.literal("On Player Near: " + cfg.onPlayerNearby.label));
                }).bounds(bx, y + 52, 220, 20).build());
                addRenderableWidget(Button.builder(Component.literal("Target Diamonds: " + onOff(cfg.targetDiamond)), b -> {
                    cfg.targetDiamond = !cfg.targetDiamond;
                    b.setMessage(Component.literal("Target Diamonds: " + onOff(cfg.targetDiamond)));
                }).bounds(bx, y + 78, 220, 20).build());
            }
            case 2 -> {
                addRenderableWidget(Button.builder(Component.literal("Auto-Upgrade Tools: " + onOff(cfg.autoUpgradeTools)), b -> {
                    cfg.autoUpgradeTools = !cfg.autoUpgradeTools;
                    b.setMessage(Component.literal("Auto-Upgrade Tools: " + onOff(cfg.autoUpgradeTools)));
                }).bounds(bx, y, 220, 20).build());
                addRenderableWidget(Button.builder(Component.literal("Auto-Craft Table & Furnace: " + onOff(cfg.autoCraftTable)), b -> {
                    cfg.autoCraftTable = !cfg.autoCraftTable;
                    cfg.autoCraftFurnace = cfg.autoCraftTable;
                    b.setMessage(Component.literal("Auto-Craft Table & Furnace: " + onOff(cfg.autoCraftTable)));
                }).bounds(bx, y + 26, 220, 20).build());
                addRenderableWidget(Button.builder(Component.literal("Auto-Smelt Ores: " + onOff(cfg.autoSmelt)), b -> {
                    cfg.autoSmelt = !cfg.autoSmelt;
                    b.setMessage(Component.literal("Auto-Smelt Ores: " + onOff(cfg.autoSmelt)));
                }).bounds(bx, y + 52, 220, 20).build());
                addRenderableWidget(Button.builder(Component.literal("Scan Inventory Now"), b -> {
                    tm.scanInventory(this.minecraft);
                }).bounds(bx, y + 78, 220, 20).build());
            }
            case 3 -> {
                addRenderableWidget(Button.builder(Component.literal("Avoid Lava: " + onOff(cfg.avoidLava)), b -> {
                    cfg.avoidLava = !cfg.avoidLava;
                    b.setMessage(Component.literal("Avoid Lava: " + onOff(cfg.avoidLava)));
                }).bounds(bx, y, 220, 20).build());
                addRenderableWidget(Button.builder(Component.literal("Avoid Falling Gravel: " + onOff(cfg.avoidGravel)), b -> {
                    cfg.avoidGravel = !cfg.avoidGravel;
                    b.setMessage(Component.literal("Avoid Falling Gravel: " + onOff(cfg.avoidGravel)));
                }).bounds(bx, y + 26, 220, 20).build());
                addRenderableWidget(Button.builder(Component.literal("Auto-Drop Junk: " + onOff(cfg.autoDropJunk)), b -> {
                    cfg.autoDropJunk = !cfg.autoDropJunk;
                    b.setMessage(Component.literal("Auto-Drop Junk: " + onOff(cfg.autoDropJunk)));
                }).bounds(bx, y + 52, 220, 20).build());
                addRenderableWidget(Button.builder(Component.literal("Low HP Pause: " + cfg.lowHealthHearts + " hearts"), b -> {
                    cfg.lowHealthHearts = cfg.lowHealthHearts >= 8 ? 2 : cfg.lowHealthHearts + 1;
                    b.setMessage(Component.literal("Low HP Pause: " + cfg.lowHealthHearts + " hearts"));
                }).bounds(bx, y + 78, 220, 20).build());
            }
            case 4 -> {
                addRenderableWidget(Button.builder(Component.literal("Show Corner HUD: " + onOff(cfg.showHud)), b -> {
                    cfg.showHud = !cfg.showHud;
                    b.setMessage(Component.literal("Show Corner HUD: " + onOff(cfg.showHud)));
                }).bounds(bx, y, 220, 20).build());
            }
        }

        String startLabel = tm.running ? "§cStop AutoMiner" : "§aStart AutoMiner";
        addRenderableWidget(Button.builder(Component.literal(startLabel), b -> {
            tm.toggle(cfg);
            b.setMessage(Component.literal(tm.running ? "§cStop AutoMiner" : "§aStart AutoMiner"));
        }).bounds(centerX - 80, this.height - 34, 160, 22).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        this.renderBackground(g, mouseX, mouseY, delta);
        super.render(g, mouseX, mouseY, delta);

        TaskManager tm = AutoMinerMod.TASKS;
        g.drawCenteredString(this.font, this.title, this.width / 2, 10, 0xFFFFFF);

        String statusLine = String.format("Status: %s | Best Tool: %s | Diamonds: %d/%d | Nearby: %d",
                tm.status, tm.bestPickaxe, tm.diamondCount, AutoMinerMod.CONFIG.targetDiamonds, tm.nearbyPlayers);
        g.drawCenteredString(this.font, statusLine, this.width / 2, this.height - 50, 0xDDDDDD);
    }

    private String onOff(boolean v) {
        return v ? "§aON" : "§cOFF";
    }
}

package com.example.autominer;

import java.util.HashSet;
import java.util.Set;

public class AutoMinerConfig {
    // Tab 1: Tasks
    public String activeGoal = "Full Diamond Armor";
    public int targetDiamonds = 24;

    // Tab 2: Mining & Proximity
    public boolean directOrePath = true;
    public int proximityRadius = 48;
    public ProximityAction onPlayerNearby = ProximityAction.SWITCH_STANDARD;
    public Set<String> friendWhitelist = new HashSet<>();
    public boolean targetCoal = true;
    public boolean targetIron = true;
    public boolean targetGold = false;
    public boolean targetDiamond = true;
    public int minY = -59;
    public int maxY = -50;

    // Tab 3: Progression & Crafting
    public boolean autoUpgradeTools = true;
    public boolean autoCraftTable = true;
    public boolean autoCraftFurnace = true;
    public boolean autoCraftSticks = true;
    public boolean autoCraftTorches = true;
    public boolean autoSmelt = true;

    // Tab 4: Inventory & Safety
    public boolean avoidLava = true;
    public boolean avoidGravel = true;
    public boolean avoidDrops = true;
    public boolean autoEat = true;
    public int lowHealthHearts = 4;
    public boolean autoDropJunk = true;

    // Tab 5: HUD & Controls
    public boolean showHud = true;

    public enum ProximityAction {
        SWITCH_STANDARD("Switch to Standard Mining"),
        PAUSE("Pause & Stand Still"),
        STOP("Stop Task");

        public final String label;
        ProximityAction(String label) { this.label = label; }
    }
}

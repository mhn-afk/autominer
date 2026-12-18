package com.example.autominer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.List;

public class TaskManager {
    public boolean running = false;
    public String status = "Idle";
    public int nearbyPlayers = 0;
    public int diamondCount = 0;
    public String bestPickaxe = "None";

    private int scanCooldown = 0;
    private BlockPos currentTarget = null;

    public void toggle(AutoMinerConfig config) {
        running = !running;
        if (running) {
            status = "Scanning...";
            currentTarget = null;
        } else {
            stopAll();
        }
    }

    public void stopAll() {
        running = false;
        status = "Idle";
        currentTarget = null;
        Minecraft mc = Minecraft.getInstance();
        if (mc.options != null) {
            mc.options.keyUp.setDown(false);
            mc.options.keyAttack.setDown(false);
        }
    }

    public void tick(Minecraft mc, AutoMinerConfig config) {
        if (mc.player == null || mc.level == null) return;

        if (scanCooldown-- <= 0) {
            scanCooldown = 10;
            scanInventory(mc);
            nearbyPlayers = countNearbyPlayers(mc, config);
        }

        if (!running) return;

        if (mc.player.getHealth() <= config.lowHealthHearts * 2.0f) {
            status = "Paused (Low HP)";
            mc.player.displayClientMessage(Component.literal("§c[AutoMiner] Paused due to low health!"), false);
            running = false;
            return;
        }

        boolean playerNear = nearbyPlayers > 0;
        if (playerNear) {
            switch (config.onPlayerNearby) {
                case STOP -> {
                    stopAll();
                    status = "Stopped (Player Nearby)";
                    return;
                }
                case PAUSE -> {
                    status = "Paused (Player Nearby)";
                    mc.options.keyUp.setDown(false);
                    return;
                }
                case SWITCH_STANDARD -> status = "Standard Mining (Player Nearby)";
            }
        } else {
            status = config.directOrePath ? "Direct Ore Path (Clear)" : "Standard Mining";
        }

        if (diamondCount >= config.targetDiamonds) {
            status = "Goal Reached!";
            running = false;
            mc.player.displayClientMessage(Component.literal("§a[AutoMiner] Reached " + diamondCount + " diamonds!"), false);
            return;
        }

        if (!playerNear && config.directOrePath && currentTarget == null) {
            currentTarget = findNearestOre(mc, config);
            if (currentTarget != null) {
                status = "Targeting " + currentTarget.getX() + ", " + currentTarget.getY() + ", " + currentTarget.getZ();
            }
        }
    }

    public void scanInventory(Minecraft mc) {
        if (mc.player == null) return;
        int diamonds = 0;
        String best = "None";
        int bestTier = 0;

        for (int i = 0; i < mc.player.getInventory().getContainerSize(); i++) {
            ItemStack stack = mc.player.getInventory().getItem(i);
            if (stack.isEmpty()) continue;
            Item item = stack.getItem();

            if (item == Items.DIAMOND) diamonds += stack.getCount();

            int tier = pickaxeTier(item);
            if (tier > bestTier) {
                bestTier = tier;
                best = stack.getHoverName().getString();
            }
        }
        diamondCount = diamonds;
        bestPickaxe = best;
    }

    private int pickaxeTier(Item item) {
        if (item == Items.NETHERITE_PICKAXE) return 5;
        if (item == Items.DIAMOND_PICKAXE) return 4;
        if (item == Items.IRON_PICKAXE) return 3;
        if (item == Items.STONE_PICKAXE) return 2;
        if (item == Items.WOODEN_PICKAXE) return 1;
        return 0;
    }

    private int countNearbyPlayers(Minecraft mc, AutoMinerConfig config) {
        int count = 0;
        double maxDistSq = (double) config.proximityRadius * config.proximityRadius;
        for (AbstractClientPlayer other : mc.level.players()) {
            if (other == mc.player) continue;
            String name = other.getName().getString();
            if (config.friendWhitelist.contains(name)) continue;
            if (other.distanceToSqr(mc.player) <= maxDistSq) {
                count++;
            }
        }
        return count;
    }

    private BlockPos findNearestOre(Minecraft mc, AutoMinerConfig config) {
        BlockPos origin = mc.player.blockPosition();
        int radius = 24;
        List<Block> targets = new ArrayList<>();
        if (config.targetDiamond) {
            targets.add(Blocks.DIAMOND_ORE);
            targets.add(Blocks.DEEPSLATE_DIAMOND_ORE);
        }
        if (config.targetIron) {
            targets.add(Blocks.IRON_ORE);
            targets.add(Blocks.DEEPSLATE_IRON_ORE);
        }
        if (config.targetCoal) {
            targets.add(Blocks.COAL_ORE);
            targets.add(Blocks.DEEPSLATE_COAL_ORE);
        }
        if (config.targetGold) {
            targets.add(Blocks.GOLD_ORE);
            targets.add(Blocks.DEEPSLATE_GOLD_ORE);
        }

        BlockPos closest = null;
        double closestDist = Double.MAX_VALUE;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                int y = origin.getY() + dy;
                if (y < config.minY || y > config.maxY) continue;
                for (int dz = -radius; dz <= radius; dz++) {
                    pos.set(origin.getX() + dx, y, origin.getZ() + dz);
                    Block b = mc.level.getBlockState(pos).getBlock();
                    if (targets.contains(b)) {
                        double d = pos.distSqr(origin);
                        if (d < closestDist) {
                            closestDist = d;
                            closest = pos.immutable();
                        }
                    }
                }
            }
        }
        return closest;
    }
}

package com.keros.ffa.altar;

import java.util.ArrayList;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.hanging.HangingBreakEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;

public class fuckyou2
implements Listener {
    @EventHandler
    public void blockBreak(BlockBreakEvent e) {
        if (e.getBlock().getType() != Material.STRIPPED_CRIMSON_HYPHAE) {
            int radius = 2;
            Location loc = e.getBlock().getLocation();
            World world = loc.getWorld();
            int cx = loc.getBlockX();
            int cy = loc.getBlockY();
            int cz = loc.getBlockZ();
            for (int x = -radius; x <= radius; ++x) {
                for (int y = -radius; y <= radius; ++y) {
                    for (int z = -radius; z <= radius; ++z) {
                        Block block = world.getBlockAt(cx + x, cy + y, cz + z);
                        if (block.getType() != Material.STRUCTURE_BLOCK) continue;
                        e.setCancelled(true);
                    }
                }
            }
        }
    }

    @EventHandler
    public void onExplosion(EntityExplodeEvent event) {
        ArrayList<Block> toRemove = new ArrayList<Block>();
        for (Block block : event.blockList()) {
            if (block.getType() != Material.STRUCTURE_BLOCK) continue;
            toRemove.add(block);
        }
        event.blockList().removeAll(toRemove);
    }

    @EventHandler
    public void onHangingBreak(HangingBreakEvent event) {
        int radius = 2;
        Location loc = event.getEntity().getLocation();
        World world = loc.getWorld();
        int cx = loc.getBlockX();
        int cy = loc.getBlockY();
        int cz = loc.getBlockZ();
        for (int x = -radius; x <= radius; ++x) {
            for (int y = -radius; y <= radius; ++y) {
                for (int z = -radius; z <= radius; ++z) {
                    Block block = world.getBlockAt(cx + x, cy + y, cz + z);
                    if (block.getType() != Material.STRUCTURE_BLOCK) continue;
                    event.setCancelled(true);
                }
            }
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEntityEvent e2) {
        if (e2.getRightClicked().getType() == EntityType.ITEM_FRAME) {
            int radius = 2;
            Location loc = e2.getRightClicked().getLocation();
            World world = loc.getWorld();
            int cx = loc.getBlockX();
            int cy = loc.getBlockY();
            int cz = loc.getBlockZ();
            for (int x = -radius; x <= radius; ++x) {
                for (int y = -radius; y <= radius; ++y) {
                    for (int z = -radius; z <= radius; ++z) {
                        Block block = world.getBlockAt(cx + x, cy + y, cz + z);
                        if (block.getType() != Material.STRUCTURE_BLOCK) continue;
                        e2.setCancelled(true);
                    }
                }
            }
        }
    }

    @EventHandler
    public void onInteract(EntityDamageByEntityEvent e3) {
        if (e3.getEntityType() == EntityType.ITEM_FRAME) {
            int radius = 2;
            Location loc = e3.getEntity().getLocation();
            World world = loc.getWorld();
            int cx = loc.getBlockX();
            int cy = loc.getBlockY();
            int cz = loc.getBlockZ();
            for (int x = -radius; x <= radius; ++x) {
                for (int y = -radius; y <= radius; ++y) {
                    for (int z = -radius; z <= radius; ++z) {
                        Block block = world.getBlockAt(cx + x, cy + y, cz + z);
                        if (block.getType() != Material.STRUCTURE_BLOCK) continue;
                        e3.setCancelled(true);
                    }
                }
            }
        }
    }

    @EventHandler
    public void onInteract(BlockPlaceEvent e4) {
        int radius = 2;
        Location loc = e4.getBlock().getLocation();
        World world = loc.getWorld();
        int cx = loc.getBlockX();
        int cy = loc.getBlockY();
        int cz = loc.getBlockZ();
        for (int x = -radius; x <= radius; ++x) {
            for (int y = -radius; y <= radius; ++y) {
                for (int z = -radius; z <= radius; ++z) {
                    Block block = world.getBlockAt(cx + x, cy + y, cz + z);
                    if (e4.getBlock().getType() == Material.STRIPPED_CRIMSON_HYPHAE) {
                        return;
                    }
                    if (block.getType() != Material.STRUCTURE_BLOCK) continue;
                    e4.setCancelled(true);
                }
            }
        }
    }
}


package com.keros.ffa.premium;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.InventoryHolder;

public final class PremiumListener implements Listener {
    private final KitManager kits;
    private final CrateManager crates;
    private final DailyManager daily;

    public PremiumListener(KitManager kits, CrateManager crates, DailyManager daily) {
        this.kits = kits;
        this.crates = crates;
        this.daily = daily;
    }

    private static boolean isOurMenu(InventoryHolder holder) {
        return holder instanceof Menus.KitMenu || holder instanceof Menus.CrateMenu;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        InventoryHolder holder = event.getView().getTopInventory().getHolder();
        if (!isOurMenu(holder)) {
            return;
        }
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)
                || event.getClickedInventory() != event.getView().getTopInventory()) {
            return;
        }

        if (holder instanceof Menus.KitMenu menu) {
            Kit kit = menu.slots.get(event.getSlot());
            if (kit != null) {
                player.closeInventory();
                kits.claimAndNotify(player, kit);
            }
        } else if (holder instanceof Menus.CrateMenu menu) {
            Kit kit = menu.slots.get(event.getSlot());
            if (kit != null) {
                crates.choose(player, menu.crate, kit);
            }
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (isOurMenu(event.getView().getTopInventory().getHolder())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();
        if (block == null || event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_BLOCK && action != Action.LEFT_CLICK_BLOCK) {
            return;
        }
        if (!crates.isCrateBlock(block)) {
            return;
        }

        event.setCancelled(true);
        CrateManager.Crate crate = crates.crateAt(block);
        if (crate != null) {
            crates.openMenu(event.getPlayer(), crate);
        }
    }

    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        if (crates.isCrateBlock(event.getBlock())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        daily.onJoin(event.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        kits.clearPending(event.getPlayer().getUniqueId());
    }
}

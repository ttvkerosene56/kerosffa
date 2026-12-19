package com.keros.ffa.premium;

import java.util.HashMap;
import java.util.Map;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

/** Inventory holders so the listener can recognise our menus. */
public final class Menus {
    private Menus() {
    }

    public static final class KitMenu implements InventoryHolder {
        final Map<Integer, Kit> slots = new HashMap<>();
        Inventory inventory;

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }

    /** The 3-row crate GUI: kits in the middle row, click one to choose it. */
    public static final class CrateMenu implements InventoryHolder {
        final CrateManager.Crate crate;
        final Map<Integer, Kit> slots = new HashMap<>();
        Inventory inventory;

        CrateMenu(CrateManager.Crate crate) {
            this.crate = crate;
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }
}

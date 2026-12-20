package com.keros.ffa.premium;

import java.lang.reflect.Method;
import java.util.Locale;
import java.util.logging.Logger;
import org.bukkit.Bukkit;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

/**
 * Resolves "altar:<key>[:amount]" kit entries through the Altar plugin's public
 * Mapping.getItem API, so kits can contain Altar items (Hyperion, Bloodlust, ...).
 * Altar is optional: entries are skipped with a warning when it is not installed.
 */
public final class AltarHook {
    private static final String PREFIX = "altar:";
    private static Method getItem;

    private AltarHook() {
    }

    public static boolean isAltarEntry(String entry) {
        return entry != null && entry.startsWith(PREFIX);
    }

    public static ItemStack parse(String entry, Logger log) {
        String[] parts = entry.split(":");
        if (parts.length < 2 || parts[1].isBlank()) {
            log.warning("Invalid altar kit entry: " + entry);
            return null;
        }

        int amount = 1;
        if (parts.length > 2) {
            try {
                amount = Integer.parseInt(parts[2].trim());
            } catch (NumberFormatException exception) {
                log.warning("Invalid altar kit amount: " + entry);
                return null;
            }
        }
        if (amount < 1) {
            log.warning("Invalid altar kit amount: " + entry);
            return null;
        }

        Method mapping = mapping(log, entry);
        if (mapping == null) {
            return null;
        }

        String key = parts[1].trim().toLowerCase(Locale.ROOT);
        try {
            ItemStack item = (ItemStack) mapping.invoke(null, key);
            if (item == null) {
                log.warning("Unknown Altar item '" + key + "' in kit entry: " + entry);
                return null;
            }
            ItemStack copy = item.clone();
            copy.setAmount(amount);
            return copy;
        } catch (Exception exception) {
            log.warning("Could not create Altar item '" + key + "': " + exception);
            return null;
        }
    }

    private static Method mapping(Logger log, String entry) {
        if (getItem != null) {
            return getItem;
        }
        Plugin altar = Bukkit.getPluginManager().getPlugin("Altar");
        if (altar == null || !altar.isEnabled()) {
            log.warning("Kit entry '" + entry + "' needs the Altar plugin, which is not installed.");
            return null;
        }
        try {
            Class<?> mapping = Class.forName("dev.catadmirer.altar.managers.Mapping", true,
                    altar.getClass().getClassLoader());
            getItem = mapping.getMethod("getItem", String.class);
            return getItem;
        } catch (Exception exception) {
            log.warning("Could not access the Altar item API for '" + entry + "': " + exception);
            return null;
        }
    }
}

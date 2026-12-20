package com.keros.ffa.altar;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Logger;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

/**
 * Altar items bundled with Kero's FFA, extracted from Altar 1.4.0 by CatAdmirer.
 * Kit entries use "altar:<key>[:amount]", for example "altar:hyperion".
 */
public final class AltarItems {
    private static final String PREFIX = "altar:";
    private static final Map<String, ItemStack> ITEMS = new HashMap<>();

    static {
        ITEMS.put("illusioncore", CreateItems.createCore());
        ITEMS.put("vulcanskull", CreateItems.createVulcanHead());
        ITEMS.put("vampireshard", CreateItems.createNightPiercerShard());
        ITEMS.put("hyperionshard", CreateItems.createHypeShard());
        ITEMS.put("wardenheart", CreateItems.createWardenHeart());
        ITEMS.put("weaponhandle", CreateItems.createWeaponHandle());
        ITEMS.put("bloodlust", CreateItems.createBloodlust());
        ITEMS.put("boneblade", CreateItems.createBoneBlade());
        ITEMS.put("frostscythe", CreateItems.createFrostScythe());
        ITEMS.put("copperpick", CreateItems.createCopperPick());
        ITEMS.put("crazyslots", CreateItems.createCrazySlots());
        ITEMS.put("hyperion", CreateItems.createHype());
        ITEMS.put("nightpiercer", CreateItems.createNightPiercer());
        ITEMS.put("nightpiercershard", CreateItems.createNightPiercerShard());
        ITEMS.put("vulcancrossbow", CreateItems.createVulcanCrossbow());
        ITEMS.put("wandofillusion", CreateItems.createWandOfIllusion());
        ITEMS.put("pureblade", CreateItems.createPureBlade());
        ITEMS.put("fabricator", CreateItems.createFabricator());
        ITEMS.put("windweaver", CreateItems.createWind());
    }

    private AltarItems() {
    }

    public static boolean isAltarEntry(String entry) {
        return entry != null && entry.startsWith(PREFIX);
    }

    /** Parses "altar:<key>[:amount]" into a new item stack, or null with a warning. */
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

        String key = parts[1].trim().toLowerCase(Locale.ROOT);
        ItemStack item = ITEMS.get(key);
        if (item == null) {
            log.warning("Unknown Altar item '" + key + "' in kit entry: " + entry);
            return null;
        }
        ItemStack copy = item.clone();
        copy.setAmount(amount);
        return copy;
    }

    /** Item stack for a key, or a vanilla material with the same name; null if unknown. */
    public static ItemStack getItem(String key) {
        ItemStack stack = ITEMS.get(key);
        if (stack != null) {
            return stack;
        }
        try {
            return ItemStack.of(Material.valueOf(key));
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }
}

package com.keros.ffa.premium;

import com.keros.ffa.altar.AltarItems;
import java.util.Locale;
import java.util.logging.Logger;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;

/** Parses "MATERIAL[:amount[:enchant=level,enchant=level]]", e.g. DIAMOND_SWORD::sharpness=3,unbreaking=2 */
final class ItemParser {
    private ItemParser() {
    }

    static ItemStack parse(String entry, Logger log) {
        if (AltarItems.isAltarEntry(entry)) {
            return AltarItems.parse(entry, log);
        }
        String[] parts = entry.split(":", 3);
        Material material = Material.matchMaterial(parts[0].trim());
        if (material == null || !material.isItem()) {
            log.warning("Invalid kit material: " + parts[0]);
            return null;
        }

        int amount = 1;
        if (parts.length > 1 && !parts[1].isBlank()) {
            try {
                amount = Integer.parseInt(parts[1].trim());
            } catch (NumberFormatException exception) {
                log.warning("Invalid kit amount: " + entry);
                return null;
            }
        }
        if (amount < 1) {
            log.warning("Invalid kit amount: " + entry);
            return null;
        }

        ItemStack item = new ItemStack(material, amount);
        if (parts.length > 2 && !parts[2].isBlank()) {
            for (String enchantEntry : parts[2].split(",")) {
                String[] kv = enchantEntry.split("=", 2);
                Enchantment enchantment = Registry.ENCHANTMENT.get(
                        NamespacedKey.minecraft(kv[0].trim().toLowerCase(Locale.ROOT)));
                if (enchantment == null) {
                    log.warning("Invalid enchantment in kit item: " + enchantEntry);
                    continue;
                }
                int level = 1;
                if (kv.length > 1) {
                    try {
                        level = Integer.parseInt(kv[1].trim());
                    } catch (NumberFormatException exception) {
                        log.warning("Invalid enchantment level: " + enchantEntry);
                        continue;
                    }
                }
                item.addUnsafeEnchantment(enchantment, level);
            }
        }
        return item;
    }
}

package com.keros.ffa.premium;

import com.keros.ffa.KerosFFA;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

/**
 * Crates: keys are a saved number per player (a currency, not an item).
 * Opening a crate shows a 3-row GUI with the crate's kits in the middle row.
 * Clicking one spends 1 key and gives a ONE-TIME use of that kit.
 */
public final class CrateManager {
    public record Crate(String id, String display, List<String> kitIds) {
    }

    private static final int MAX_KITS = 9;

    private final KerosFFA plugin;
    private final PremiumConfig config;
    private final PlayerData data;
    private final KitManager kits;
    private final Map<String, Crate> crates = new LinkedHashMap<>();
    /** "world,x,y,z" -> crate id */
    private final Map<String, String> blocks = new HashMap<>();

    public CrateManager(KerosFFA plugin, PremiumConfig config, PlayerData data, KitManager kits) {
        this.plugin = plugin;
        this.config = config;
        this.data = data;
        this.kits = kits;
    }

    public void reload() {
        crates.clear();
        ConfigurationSection section = config.yaml().getConfigurationSection("crates");
        if (section != null) {
            for (String key : section.getKeys(false)) {
                List<String> kitIds = new ArrayList<>();
                List<?> rewards = section.getList(key + ".rewards");
                if (rewards != null) {
                    for (Object entry : rewards) {
                        // Accepts "kit_id" or the older { kit: kit_id, weight: n } form.
                        Object value = entry instanceof Map<?, ?> map ? map.get("kit") : entry;
                        if (value == null) {
                            continue;
                        }
                        String kitId = String.valueOf(value).toLowerCase(Locale.ROOT);
                        if (kits.get(kitId) == null) {
                            plugin.getLogger().warning("Crate '" + key + "' lists unknown kit '" + kitId + "'.");
                        } else if (!kitIds.contains(kitId)) {
                            kitIds.add(kitId);
                        }
                    }
                }
                if (kitIds.size() > MAX_KITS) {
                    plugin.getLogger().warning("Crate '" + key + "' has more than " + MAX_KITS
                            + " kits; only the first " + MAX_KITS + " fit in the GUI.");
                    kitIds = new ArrayList<>(kitIds.subList(0, MAX_KITS));
                }
                if (kitIds.isEmpty()) {
                    plugin.getLogger().warning("Crate '" + key + "' has no valid kits, skipping.");
                    continue;
                }
                String id = key.toLowerCase(Locale.ROOT);
                crates.put(id, new Crate(id, section.getString(key + ".display", key), List.copyOf(kitIds)));
            }
        }

        blocks.clear();
        for (String entry : data.crateBlocks()) {
            String[] parts = entry.split(",");
            if (parts.length == 5) {
                blocks.put(parts[0] + "," + parts[1] + "," + parts[2] + "," + parts[3], parts[4]);
            }
        }
    }

    public Crate get(String id) {
        return id == null ? null : crates.get(id.toLowerCase(Locale.ROOT));
    }

    public Collection<Crate> all() {
        return crates.values();
    }

    // ---- crate blocks ----

    private static String key(Block block) {
        return block.getWorld().getName() + "," + block.getX() + "," + block.getY() + "," + block.getZ();
    }

    public Crate crateAt(Block block) {
        String id = blocks.get(key(block));
        return id == null ? null : crates.get(id);
    }

    public boolean isCrateBlock(Block block) {
        return blocks.containsKey(key(block));
    }

    public void setBlock(Block block, Crate crate) {
        blocks.put(key(block), crate.id());
        persistBlocks();
    }

    public boolean removeBlock(Block block) {
        boolean removed = blocks.remove(key(block)) != null;
        if (removed) {
            persistBlocks();
        }
        return removed;
    }

    private void persistBlocks() {
        List<String> entries = new ArrayList<>();
        blocks.forEach((location, crate) -> entries.add(location + "," + crate));
        data.setCrateBlocks(entries);
    }

    // ---- keys (saved per player) ----

    public int keys(UUID id, Crate crate) {
        return data.keys(id, crate.id());
    }

    public void giveKeys(UUID id, Crate crate, int amount) {
        data.setKeys(id, crate.id(), data.keys(id, crate.id()) + amount);
    }

    /** Removes up to amount keys (never below 0). Returns how many were removed. */
    public int takeKeys(UUID id, Crate crate, int amount) {
        int have = data.keys(id, crate.id());
        int taken = Math.min(have, amount);
        data.setKeys(id, crate.id(), have - taken);
        return taken;
    }

    // ---- GUI ----

    /** 3-row GUI, kits centered in the middle row. */
    public void openMenu(Player player, Crate crate) {
        Menus.CrateMenu menu = new Menus.CrateMenu(crate);
        int keys = keys(player.getUniqueId(), crate);
        Inventory inventory = Bukkit.createInventory(menu, 27, config.text(config.raw("crate-title",
                "crate", crate.display(), "keys", String.valueOf(keys))));
        menu.inventory = inventory;

        ItemStack filler = named(Material.GRAY_STAINED_GLASS_PANE, Component.text(" "));
        for (int slot = 0; slot < 27; slot++) {
            inventory.setItem(slot, filler);
        }

        int count = crate.kitIds().size();
        int start = 9 + (9 - count) / 2;
        for (int i = 0; i < count; i++) {
            Kit kit = kits.get(crate.kitIds().get(i));
            if (kit == null) {
                continue;
            }
            List<String> lore = new ArrayList<>();
            lore.add(keys > 0 ? "&eClick to choose this kit" : "&cYou have no keys");
            lore.add("&7Gives you &f1 one-time use");
            lore.add("");
            lore.addAll(kits.itemLines(kit));
            inventory.setItem(start + i, kits.icon(kit, lore));
            menu.slots.put(start + i, kit);
        }
        player.openInventory(inventory);
    }

    /** Spends 1 key and gives a one-time use of the chosen kit. */
    public void choose(Player player, Crate crate, Kit kit) {
        UUID id = player.getUniqueId();
        player.closeInventory();
        if (takeKeys(id, crate, 1) < 1) {
            config.send(player, "crate-no-key", "crate", KitManager.d(crate.display()));
            return;
        }
        kits.giveVouchers(id, kit, 1);
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1f);
        config.send(player, "crate-chosen", "kit", KitManager.d(kit.display()),
                "crate", KitManager.d(crate.display()));
    }

    private ItemStack named(Material material, Component name) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        meta.displayName(name);
        stack.setItemMeta(meta);
        return stack;
    }
}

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
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;

public final class KitManager {
    /** Where a kit use comes from: the player's rank (cooldown) or a one-time crate use. */
    private enum Source { RANK, VOUCHER, NONE }

    private final KerosFFA plugin;
    private final PremiumConfig config;
    private final PlayerData data;
    private final RankManager ranks;
    private final Map<String, Kit> kits = new LinkedHashMap<>();
    /** Kit a player picked in the lobby; given when they enter the FFA. */
    private final Map<UUID, String> pending = new HashMap<>();

    public KitManager(KerosFFA plugin, PremiumConfig config, PlayerData data, RankManager ranks) {
        this.plugin = plugin;
        this.config = config;
        this.data = data;
        this.ranks = ranks;
    }

    public void reload() {
        kits.clear();
        ConfigurationSection section = config.yaml().getConfigurationSection("kits");
        if (section != null) {
            for (String key : section.getKeys(false)) {
                List<ItemStack> items = new ArrayList<>();
                for (String entry : section.getStringList(key + ".items")) {
                    ItemStack item = ItemParser.parse(entry, plugin.getLogger());
                    if (item != null) {
                        items.add(item);
                    }
                }
                if (items.isEmpty()) {
                    plugin.getLogger().warning("Kit '" + key + "' has no valid items, skipping.");
                    continue;
                }

                Material icon = Material.matchMaterial(section.getString(key + ".icon", "CHEST"));
                if (icon == null || !icon.isItem()) {
                    icon = Material.CHEST;
                }
                String rank = section.getString(key + ".rank", "none").toLowerCase(Locale.ROOT);
                if (rank.equals("default") || rank.isBlank()) {
                    rank = "none";
                }
                boolean crateOnly = section.getBoolean(key + ".crate-only", false);
                if (!crateOnly && !rank.equals("none") && !ranks.exists(rank)) {
                    plugin.getLogger().warning("Kit '" + key + "' needs unknown rank '" + rank + "'.");
                }
                kits.put(key.toLowerCase(Locale.ROOT), new Kit(
                        key.toLowerCase(Locale.ROOT),
                        section.getString(key + ".display", key),
                        icon,
                        rank,
                        Math.max(0, section.getLong(key + ".cooldown", 0)),
                        crateOnly,
                        List.copyOf(items)
                ));
            }
        }
        pending.values().removeIf(id -> !kits.containsKey(id));
    }

    public Kit get(String id) {
        return id == null ? null : kits.get(id.toLowerCase(Locale.ROOT));
    }

    public Collection<Kit> all() {
        return kits.values();
    }

    public void clearPending(UUID id) {
        pending.remove(id);
    }

    // ---- access / cooldown / one-time uses ----

    private boolean byRank(Player player, Kit kit) {
        return !kit.crateOnly() && ranks.meets(player, kit.rank());
    }

    public long remainingMillis(UUID id, Kit kit) {
        return Math.max(0L, data.cooldownEnd(id, kit.id()) - System.currentTimeMillis());
    }

    public void resetCooldown(UUID id, Kit kit) {
        data.setCooldownEnd(id, kit.id(), 0L);
    }

    /** One-time uses a player owns for a kit. */
    public int vouchers(UUID id, Kit kit) {
        return data.vouchers(id, kit.id());
    }

    public void giveVouchers(UUID id, Kit kit, int amount) {
        data.setVouchers(id, kit.id(), data.vouchers(id, kit.id()) + amount);
    }

    /** Rank use if the rank allows it and no cooldown, otherwise a one-time use if owned. */
    private Source resolve(Player player, Kit kit) {
        UUID id = player.getUniqueId();
        if (byRank(player, kit) && remainingMillis(id, kit) == 0) {
            return Source.RANK;
        }
        if (vouchers(id, kit) > 0) {
            return Source.VOUCHER;
        }
        return Source.NONE;
    }

    private void consume(Player player, Kit kit, Source source) {
        UUID id = player.getUniqueId();
        if (source == Source.RANK) {
            if (kit.cooldownSeconds() > 0) {
                data.setCooldownEnd(id, kit.id(), System.currentTimeMillis() + kit.cooldownSeconds() * 1000L);
            }
        } else if (source == Source.VOUCHER) {
            data.setVouchers(id, kit.id(), data.vouchers(id, kit.id()) - 1);
        }
    }

    private void notifyUsed(Player player, Kit kit, Source source) {
        if (source == Source.VOUCHER) {
            config.send(player, "kit-claimed-once", "kit", d(kit.display()),
                    "left", String.valueOf(vouchers(player.getUniqueId(), kit)));
        } else {
            config.send(player, "kit-claimed", "kit", d(kit.display()));
        }
    }

    private void notifyDenied(Player player, Kit kit) {
        if (byRank(player, kit)) {
            config.send(player, "kit-cooldown", "kit", d(kit.display()),
                    "time", formatTime(remainingMillis(player.getUniqueId(), kit)));
        } else if (kit.crateOnly()) {
            config.send(player, "kit-crate-only", "kit", d(kit.display()));
        } else {
            config.send(player, "kit-no-access", "kit", d(kit.display()),
                    "rank", d(ranks.display(kit.rank())));
        }
    }

    // ---- claiming ----

    /** In the FFA: gives the kit now. In the lobby: selects it for the next FFA entry. */
    public void claimAndNotify(Player player, Kit kit) {
        Source source = resolve(player, kit);
        if (source == Source.NONE) {
            notifyDenied(player, kit);
            return;
        }
        if (plugin.getFfaManager().isActive(player)) {
            deliver(player, kit);
            consume(player, kit, source);
            notifyUsed(player, kit, source);
        } else {
            pending.put(player.getUniqueId(), kit.id());
            config.send(player, "kit-queued", "kit", d(kit.display()));
        }
    }

    /**
     * Called by FfaManager when a player enters the FFA (inventory already cleared).
     * @return true if a premium kit was given, so the default kit should be skipped.
     */
    public boolean deliverPending(Player player) {
        String id = pending.remove(player.getUniqueId());
        if (id == null) {
            return false;
        }
        Kit kit = kits.get(id);
        if (kit == null) {
            return false;
        }
        Source source = resolve(player, kit);
        if (source == Source.NONE) {
            notifyDenied(player, kit);
            return false;
        }
        deliver(player, kit);
        consume(player, kit, source);
        notifyUsed(player, kit, source);
        return true;
    }

    private void deliver(Player player, Kit kit) {
        PlayerInventory inv = player.getInventory();
        for (ItemStack original : kit.items()) {
            ItemStack item = original.clone();
            String name = item.getType().name();
            if (name.endsWith("_HELMET")) {
                inv.setHelmet(item);
            } else if (name.endsWith("_CHESTPLATE")) {
                inv.setChestplate(item);
            } else if (name.endsWith("_LEGGINGS")) {
                inv.setLeggings(item);
            } else if (name.endsWith("_BOOTS")) {
                inv.setBoots(item);
            } else if (item.getType() == Material.SHIELD && inv.getItemInOffHand().getType() == Material.AIR) {
                inv.setItemInOffHand(item);
            } else {
                for (ItemStack leftover : inv.addItem(item).values()) {
                    player.getWorld().dropItemNaturally(player.getLocation(), leftover);
                }
            }
        }
    }

    // ---- menu ----

    public void openMenu(Player player) {
        List<Kit> list = new ArrayList<>(kits.values());
        int size = Math.min(54, Math.max(9, ((list.size() + 8) / 9) * 9));
        Menus.KitMenu menu = new Menus.KitMenu();
        Inventory inventory = Bukkit.createInventory(menu, size, config.text(config.raw("menu-title")));
        menu.inventory = inventory;

        int slot = 0;
        for (Kit kit : list) {
            if (slot >= size) {
                break;
            }
            inventory.setItem(slot, menuIcon(player, kit));
            menu.slots.put(slot, kit);
            slot++;
        }
        player.openInventory(inventory);
    }

    private ItemStack menuIcon(Player player, Kit kit) {
        UUID id = player.getUniqueId();
        List<String> lore = new ArrayList<>();
        String action = plugin.getFfaManager().isActive(player) ? "claim" : "select";
        Source source = resolve(player, kit);
        switch (source) {
            case RANK -> lore.add("&aReady - click to " + action);
            case VOUCHER -> lore.add("&aOne-time use ready - click to " + action);
            case NONE -> {
                if (byRank(player, kit)) {
                    lore.add("&cOn cooldown: " + formatTime(remainingMillis(id, kit)));
                } else if (kit.crateOnly()) {
                    lore.add("&cFound in crates only");
                } else {
                    lore.add("&cRequires " + ranks.display(kit.rank()));
                }
            }
        }
        int owned = vouchers(id, kit);
        if (owned > 0) {
            lore.add("&dOne-time uses owned: &f" + owned);
        }
        if (!kit.crateOnly()) {
            lore.add("&7Cooldown: &f" + (kit.cooldownSeconds() > 0 ? formatTime(kit.cooldownSeconds() * 1000L) : "none"));
        }
        lore.add("");
        lore.addAll(itemLines(kit));
        return icon(kit, lore);
    }

    /** Kit icon with name and the given lore lines (legacy & codes). */
    public ItemStack icon(Kit kit, List<String> lore) {
        ItemStack stack = new ItemStack(kit.icon());
        ItemMeta meta = stack.getItemMeta();
        meta.displayName(config.text(kit.display()).decoration(TextDecoration.ITALIC, false));
        meta.lore(lore.stream()
                .map(line -> config.text(line).decoration(TextDecoration.ITALIC, false))
                .toList());
        stack.setItemMeta(meta);
        return stack;
    }

    public List<String> itemLines(Kit kit) {
        List<String> lines = new ArrayList<>();
        for (ItemStack item : kit.items()) {
            String name = pretty(item.getType());
            ItemMeta meta = item.getItemMeta();
            if (meta != null && meta.hasDisplayName()) {
                name = PlainTextComponentSerializer.plainText().serialize(meta.displayName());
            }
            String line = "&8- &f" + item.getAmount() + "x " + name;
            if (!item.getEnchantments().isEmpty()) {
                line += " &5(enchanted)";
            }
            lines.add(line);
        }
        return lines;
    }

    // ---- helpers ----

    /** Display text followed by &e so the rest of the yellow message keeps its color. */
    public static String d(String display) {
        return display + "&e";
    }

    private static String pretty(Material material) {
        StringBuilder out = new StringBuilder();
        for (String word : material.name().toLowerCase(Locale.ROOT).split("_")) {
            if (!out.isEmpty()) {
                out.append(' ');
            }
            out.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return out.toString();
    }

    public static String formatTime(long millis) {
        long seconds = (millis + 999) / 1000;
        long h = seconds / 3600;
        long m = (seconds % 3600) / 60;
        long s = seconds % 60;
        StringBuilder out = new StringBuilder();
        if (h > 0) {
            out.append(h).append("h ");
        }
        if (m > 0) {
            out.append(m).append("m ");
        }
        if (s > 0 || out.isEmpty()) {
            out.append(s).append("s");
        }
        return out.toString().trim();
    }
}

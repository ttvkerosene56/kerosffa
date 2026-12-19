package com.keros.ffa.premium;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

/** Persistent data in data.yml: ranks, kit cooldowns, one-time kit uses, crate keys, crate blocks. */
public final class PlayerData {
    private final JavaPlugin plugin;
    private final File file;
    private YamlConfiguration yaml;

    public PlayerData(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "data.yml");
        load();
    }

    public void load() {
        yaml = YamlConfiguration.loadConfiguration(file);
    }

    public void save() {
        try {
            plugin.getDataFolder().mkdirs();
            yaml.save(file);
        } catch (IOException exception) {
            plugin.getLogger().severe("Could not save data.yml: " + exception.getMessage());
        }
    }

    private String path(UUID id) {
        return "players." + id;
    }

    public String rank(UUID id) {
        return yaml.getString(path(id) + ".rank");
    }

    public void setRank(UUID id, String rank) {
        yaml.set(path(id) + ".rank", rank);
        save();
    }

    public long cooldownEnd(UUID id, String kit) {
        return yaml.getLong(path(id) + ".cooldowns." + kit, 0L);
    }

    public void setCooldownEnd(UUID id, String kit, long epochMillis) {
        yaml.set(path(id) + ".cooldowns." + kit, epochMillis <= 0 ? null : epochMillis);
        save();
    }

    /** One-time kit uses won from crates (or given by admins). */
    public int vouchers(UUID id, String kit) {
        return yaml.getInt(path(id) + ".vouchers." + kit, 0);
    }

    public void setVouchers(UUID id, String kit, int amount) {
        yaml.set(path(id) + ".vouchers." + kit, amount <= 0 ? null : amount);
        save();
    }

    /** When the player last got their daily rank reward (epoch millis, 0 = never). */
    public long lastDaily(UUID id) {
        return yaml.getLong(path(id) + ".last-daily", 0L);
    }

    public void setLastDaily(UUID id, long epochMillis) {
        yaml.set(path(id) + ".last-daily", epochMillis);
        save();
    }

    public int keys(UUID id, String crate) {
        return yaml.getInt(path(id) + ".keys." + crate, 0);
    }

    public void setKeys(UUID id, String crate, int amount) {
        yaml.set(path(id) + ".keys." + crate, amount <= 0 ? null : amount);
        save();
    }

    public List<String> crateBlocks() {
        return yaml.getStringList("crate-blocks");
    }

    public void setCrateBlocks(List<String> entries) {
        yaml.set("crate-blocks", entries);
        save();
    }

    public int kills(UUID id) {
        return yaml.getInt(path(id) + ".kills", 0);
    }

    public void addKill(UUID id) {
        yaml.set(path(id) + ".kills", kills(id) + 1);
        save();
    }

    public Map<UUID, Integer> killCounts() {
        Map<UUID, Integer> counts = new HashMap<>();
        ConfigurationSection players = yaml.getConfigurationSection("players");
        if (players == null) {
            return counts;
        }

        for (String key : players.getKeys(false)) {
            try {
                UUID id = UUID.fromString(key);
                int kills = yaml.getInt(path(id) + ".kills", 0);
                if (kills > 0) {
                    counts.put(id, kills);
                }
            } catch (IllegalArgumentException ignored) {
            }
        }
        return counts;
    }
}

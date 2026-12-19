package com.keros.ffa.premium;

import com.keros.ffa.KerosFFA;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

/**
 * Daily crate keys for ranks. Rewards are set per rank in premium.yml under
 * ranks.<id>.daily-rewards (crate id -> amount). A player gets the rewards of their current rank
 * once every daily.cooldown-hours, automatically (daily.auto-claim) or with /daily.
 */
public final class DailyManager {
    private final KerosFFA plugin;
    private final PremiumConfig config;
    private final PlayerData data;
    private final RankManager ranks;
    private final CrateManager crates;
    /** rank id -> (crate id -> amount) */
    private final Map<String, Map<String, Integer>> rewards = new LinkedHashMap<>();
    private boolean enabled = true;
    private boolean autoClaim = true;
    private long cooldownMillis = 24L * 3600_000L;

    public DailyManager(KerosFFA plugin, PremiumConfig config, PlayerData data, RankManager ranks, CrateManager crates) {
        this.plugin = plugin;
        this.config = config;
        this.data = data;
        this.ranks = ranks;
        this.crates = crates;
    }

    public void reload() {
        enabled = config.yaml().getBoolean("daily.enabled", true);
        autoClaim = config.yaml().getBoolean("daily.auto-claim", true);
        double hours = config.yaml().getDouble("daily.cooldown-hours", 24.0);
        cooldownMillis = (long) (Math.max(0.0, hours) * 3600_000L);

        rewards.clear();
        ConfigurationSection rankSection = config.yaml().getConfigurationSection("ranks");
        if (rankSection == null) {
            return;
        }
        for (String rankKey : rankSection.getKeys(false)) {
            Map<String, Integer> map = new LinkedHashMap<>();
            ConfigurationSection section = rankSection.getConfigurationSection(rankKey + ".daily-rewards");
            if (section != null) {
                for (String crateKey : section.getKeys(false)) {
                    CrateManager.Crate crate = crates.get(crateKey);
                    int amount = section.getInt(crateKey, 0);
                    if (crate == null) {
                        plugin.getLogger().warning("Rank '" + rankKey + "' daily reward uses unknown crate '" + crateKey + "'.");
                    } else if (amount > 0) {
                        map.put(crate.id(), amount);
                    }
                }
            }
            rewards.put(rankKey.toLowerCase(Locale.ROOT), map);
        }
    }

    private Map<String, Integer> rewardsFor(String rankId) {
        return rankId == null ? Map.of() : rewards.getOrDefault(rankId, Map.of());
    }

    private long remainingMillis(UUID id) {
        return Math.max(0L, data.lastDaily(id) + cooldownMillis - System.currentTimeMillis());
    }

    private String describe(Map<String, Integer> map) {
        List<String> parts = new ArrayList<>();
        map.forEach((crateId, amount) -> {
            CrateManager.Crate crate = crates.get(crateId);
            if (crate != null) {
                parts.add(amount + "x " + crate.display() + "&e");
            }
        });
        return String.join(", ", parts);
    }

    /**
     * Gives the daily reward if the player's rank has one and it is ready.
     * When quiet is true nothing is said unless something was given.
     */
    public void claim(Player player, boolean quiet) {
        if (!enabled) {
            if (!quiet) {
                config.send(player, "daily-disabled");
            }
            return;
        }
        String rank = ranks.rankOf(player);
        if (rank == null) {
            if (!quiet) {
                config.send(player, "daily-no-rank");
            }
            return;
        }
        Map<String, Integer> reward = rewardsFor(rank);
        if (reward.isEmpty()) {
            if (!quiet) {
                config.send(player, "daily-none", "rank", KitManager.d(ranks.display(rank)));
            }
            return;
        }
        UUID id = player.getUniqueId();
        long left = remainingMillis(id);
        if (left > 0) {
            if (!quiet) {
                config.send(player, "daily-wait", "time", KitManager.formatTime(left));
            }
            return;
        }

        reward.forEach((crateId, amount) -> {
            CrateManager.Crate crate = crates.get(crateId);
            if (crate != null) {
                crates.giveKeys(id, crate, amount);
            }
        });
        data.setLastDaily(id, System.currentTimeMillis());
        config.send(player, "daily-claimed", "rank", KitManager.d(ranks.display(rank)),
                "rewards", describe(reward));
    }

    /** Periodic check for online players (auto-claim). */
    public void tick() {
        if (!enabled || !autoClaim) {
            return;
        }
        for (Player player : Bukkit.getOnlinePlayers()) {
            claim(player, true);
        }
    }

    /** A moment after joining (so permission plugins have loaded groups). */
    public void onJoin(Player player) {
        if (!enabled) {
            return;
        }
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!player.isOnline()) {
                return;
            }
            if (autoClaim) {
                claim(player, true);
            } else {
                String rank = ranks.rankOf(player);
                if (!rewardsFor(rank).isEmpty() && remainingMillis(player.getUniqueId()) == 0) {
                    config.send(player, "daily-ready");
                }
            }
        }, 40L);
    }

    /** Lists the daily rewards of every rank. */
    public void sendInfo(CommandSender to) {
        config.send(to, "daily-info-header", "time", KitManager.formatTime(cooldownMillis));
        for (String rankId : ranks.ids()) {
            Map<String, Integer> reward = rewardsFor(rankId);
            config.send(to, "daily-info-line", "rank", KitManager.d(ranks.display(rankId)),
                    "rewards", reward.isEmpty() ? "none" : describe(reward));
        }
    }
}

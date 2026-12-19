package com.keros.ffa.premium;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

/**
 * Ranks come from premium.yml, ordered lowest to highest. Players with no rank have
 * "default-rank-name". A player's rank is the higher of: the rank set with /rank set,
 * or the highest permission node kerosffa.rank.<id> they have (LuckPerms etc).
 * The ids (rank1, rank2, rank3) stay fixed; only the "name" is meant to be edited.
 */
public final class RankManager {
    private final PremiumConfig config;
    private final PlayerData data;
    private final Map<String, String> names = new LinkedHashMap<>();
    private List<String> order = new ArrayList<>();
    private String defaultName = "&7Member";

    public RankManager(PremiumConfig config, PlayerData data) {
        this.config = config;
        this.data = data;
    }

    public void reload() {
        names.clear();
        defaultName = config.yaml().getString("default-rank-name", "&7Member");
        ConfigurationSection section = config.yaml().getConfigurationSection("ranks");
        if (section != null) {
            for (String key : section.getKeys(false)) {
                names.put(key.toLowerCase(Locale.ROOT),
                        section.getString(key + ".name", section.getString(key + ".display", key)));
            }
        }
        order = new ArrayList<>(names.keySet());
    }

    public List<String> ids() {
        return order;
    }

    public boolean exists(String id) {
        return index(id) >= 0;
    }

    public int index(String id) {
        return id == null ? -1 : order.indexOf(id.toLowerCase(Locale.ROOT));
    }

    /** Colored name for a rank id. A null id means "no rank". */
    public String display(String id) {
        if (id == null) {
            return defaultName;
        }
        return names.getOrDefault(id.toLowerCase(Locale.ROOT), id);
    }

    public String plainName(String id) {
        return display(id).replaceAll("(?i)&[0-9a-fk-or]", "");
    }

    /** Matches an id (rank1) or the plain rank name (case-insensitive, _ = space). Null if none. */
    public String resolve(String input) {
        if (input == null) {
            return null;
        }
        String lower = input.toLowerCase(Locale.ROOT);
        if (exists(lower)) {
            return lower;
        }
        String wanted = lower.replace('_', ' ');
        for (String id : order) {
            if (plainName(id).equalsIgnoreCase(wanted)) {
                return id;
            }
        }
        return null;
    }

    public String storedRank(UUID id) {
        String stored = data.rank(id);
        return stored != null && exists(stored) ? stored.toLowerCase(Locale.ROOT) : null;
    }

    /** Pass null to clear the stored rank. */
    public void setRank(UUID id, String rank) {
        data.setRank(id, rank == null ? null : rank.toLowerCase(Locale.ROOT));
    }

    /** -1 means no rank. */
    public int indexOf(Player player) {
        int best = -1;
        String stored = storedRank(player.getUniqueId());
        if (stored != null) {
            best = index(stored);
        }
        for (int i = 0; i < order.size(); i++) {
            if (player.hasPermission("kerosffa.rank." + order.get(i))) {
                best = Math.max(best, i);
            }
        }
        return best;
    }

    /** Rank id, or null if the player has no rank. */
    public String rankOf(Player player) {
        int index = indexOf(player);
        return index < 0 ? null : order.get(index);
    }

    /** "none" (or blank) as the required rank means everyone qualifies. */
    public boolean meets(Player player, String required) {
        if (required == null || required.isBlank() || required.equalsIgnoreCase("none")) {
            return true;
        }
        int needed = index(required);
        return needed >= 0 && indexOf(player) >= needed;
    }
}

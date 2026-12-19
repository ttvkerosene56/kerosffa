package com.keros.ffa.premium;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

final class PlayerLookup {
    private PlayerLookup() {
    }

    /** Online player first, then a cached offline player. Null if unknown. */
    static OfflinePlayer find(String name) {
        Player online = Bukkit.getPlayerExact(name);
        if (online != null) {
            return online;
        }
        return Bukkit.getOfflinePlayerIfCached(name);
    }
}

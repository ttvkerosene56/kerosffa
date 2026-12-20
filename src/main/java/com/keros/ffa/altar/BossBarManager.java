package com.keros.ffa.altar;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.entity.Player;

public class BossBarManager {
    private static final Map<UUID, Map<String, BossBar>> bars = new ConcurrentHashMap<UUID, Map<String, BossBar>>();

    public static BossBar getOrCreate(Player player, String key, NamedTextColor color, TextDecoration deci, TextDecoration.State state) {
        return bars.computeIfAbsent(player.getUniqueId(), u -> new ConcurrentHashMap<String, BossBar>()).computeIfAbsent(key, k -> {
            BossBar bar = BossBar.bossBar((Component)((TextComponent)Component.text((String)k).color((TextColor)color)).decoration(deci, state), (float)1.0f, (BossBar.Color)BossBar.Color.YELLOW, (BossBar.Overlay)BossBar.Overlay.PROGRESS);
            player.showBossBar(bar);
            return bar;
        });
    }

    public static void remove(Player player, String key) {
        Map<String, BossBar> playerBars = bars.get(player.getUniqueId());
        if (playerBars == null) {
            return;
        }
        BossBar bar = playerBars.remove(key);
        if (bar != null) {
            player.hideBossBar(bar);
        }
        if (playerBars.isEmpty()) {
            bars.remove(player.getUniqueId());
        }
    }

    public static Map<String, BossBar> getBars(Player player) {
        return bars.get(player.getUniqueId());
    }
}


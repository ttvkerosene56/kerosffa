package com.keros.ffa;

import com.keros.ffa.premium.PlayerData;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Display;
import org.bukkit.entity.TextDisplay;

public final class LeaderboardManager {
    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacyAmpersand();

    public record Entry(UUID id, String name, int kills) {
    }

    private final KerosFFA plugin;
    private final PlayerData data;
    private Location spawn;
    private TextDisplay display;

    public LeaderboardManager(KerosFFA plugin, PlayerData data) {
        this.plugin = plugin;
        this.data = data;
    }

    public void reload() {
        spawn = LocationParser.parse(plugin.getConfig().getString("leaderboard-spawn"));
        spawnDisplay();
    }

    public void setSpawn(Location location) {
        spawn = location;
        plugin.getConfig().set("leaderboard-spawn", LocationParser.format(location));
        plugin.saveConfig();
        spawnDisplay();
    }

    public void clearSpawn() {
        spawn = null;
        plugin.getConfig().set("leaderboard-spawn", null);
        plugin.saveConfig();
        removeDisplay();
    }

    public void shutdown() {
        removeDisplay();
    }

    public void refresh() {
        if (display != null) {
            display.text(LEGACY.deserialize(legacyText()));
        }
    }

    public void show(CommandSender sender) {
        List<Entry> entries = top(10);
        if (entries.isEmpty()) {
            sender.sendMessage(LEGACY.deserialize("&cNo kills yet."));
            return;
        }

        sender.sendMessage(LEGACY.deserialize("&6&lKill Leaderboard"));
        int position = 1;
        for (Entry entry : entries) {
            sender.sendMessage(LEGACY.deserialize("&e" + position + ". &f" + entry.name()
                    + " &7- &e" + entry.kills() + " kills"));
            position++;
        }
    }

    public List<Entry> top(int limit) {
        List<Entry> entries = new ArrayList<>();
        data.killCounts().forEach((id, kills) -> entries.add(new Entry(id, playerName(id), kills)));
        entries.sort(Comparator.comparingInt(Entry::kills).reversed()
                .thenComparing(Entry::name, String.CASE_INSENSITIVE_ORDER));
        if (entries.size() > limit) {
            return new ArrayList<>(entries.subList(0, limit));
        }
        return entries;
    }

    private String playerName(UUID id) {
        OfflinePlayer player = Bukkit.getOfflinePlayer(id);
        String name = player.getName();
        return name == null ? id.toString() : name;
    }

    private void spawnDisplay() {
        removeDisplay();
        if (spawn == null || spawn.getWorld() == null) {
            return;
        }

        display = spawn.getWorld().spawn(spawn, TextDisplay.class);
        display.setPersistent(false);
        display.setBillboard(Display.Billboard.CENTER);
        display.setLineWidth(200);
        display.setSeeThrough(false);
        display.setDefaultBackground(false);
        display.setTextOpacity((byte) 255);
        refresh();
    }

    private void removeDisplay() {
        if (display != null) {
            display.remove();
            display = null;
        }
    }

    private String legacyText() {
        List<Entry> entries = top(10);
        StringBuilder text = new StringBuilder("&6&lKill Leaderboard\n");
        if (entries.isEmpty()) {
            return text.append("&7No kills yet").toString();
        }

        int position = 1;
        for (Entry entry : entries) {
            text.append("&e").append(position).append(". &f").append(entry.name())
                    .append(" &7- &e").append(entry.kills()).append(" kills");
            if (position < entries.size()) {
                text.append('\n');
            }
            position++;
        }
        return text.toString();
    }
}

package com.keros.ffa.altar;

import com.destroystokyo.paper.Title;
import com.keros.ffa.altar.CreateItems;
import com.keros.ffa.altar.BossBarManager;
import com.keros.ffa.altar.CooldownManager;
import java.util.HashSet;
import java.util.Map;
import java.util.UUID;
import me.libraryaddict.disguise.DisguiseAPI;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class BossBarUpdater
extends BukkitRunnable {
    public void run() {
        if (Bukkit.getPluginManager().getPlugin("LibsDisguises") != null) {
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (!DisguiseAPI.isDisguised((Entity)p) || CooldownManager.isEffectActive(p.getUniqueId(), "Illusion Ability")) continue;
                DisguiseAPI.undisguiseToAll((Entity)p);
                p.sendTitle(new Title(String.valueOf(ChatColor.GREEN) + "You are now " + String.valueOf(ChatColor.RED) + "VISIBLE" + String.valueOf(ChatColor.GREEN) + "."));
                p.setCooldown(CreateItems.createWandOfIllusion(), 400);
                BossBarManager.remove(p, "Illusion Ability");
            }
        }
        Bukkit.getOnlinePlayers().forEach(this::task);
    }

    private void task(Player player) {
        UUID uuid = player.getUniqueId();
        HashSet<String> activeKeys = new HashSet<String>();
        activeKeys.addAll(CooldownManager.getPlayerCooldowns(uuid).keySet());
        activeKeys.addAll(CooldownManager.getPlayerDurations(uuid).keySet());
        for (String key : activeKeys) {
            this.barupdater(player, uuid, key);
        }
        Map<String, BossBar> existingBars = BossBarManager.getBars(player);
        if (existingBars != null) {
            for (String key : new HashSet<String>(existingBars.keySet())) {
                if (activeKeys.contains(key)) continue;
                BossBarManager.remove(player, key);
            }
        }
    }

    private void barupdater(Player player, UUID uuid, String key) {
        long start;
        long expiresAt;
        if (CooldownManager.isEffectActive(uuid, key)) {
            expiresAt = CooldownManager.getPlayerDurations(uuid).get(key);
            start = CooldownManager.getDurationStart(uuid, key);
        } else if (CooldownManager.isOnCooldown(uuid, key)) {
            expiresAt = CooldownManager.getPlayerCooldowns(uuid).get(key);
            start = CooldownManager.getCooldownStart(uuid, key);
        } else {
            BossBarManager.remove(player, key);
            return;
        }
        long total = expiresAt - start;
        long left = expiresAt - System.currentTimeMillis();
        if (left <= 0L || total <= 0L) {
            BossBarManager.remove(player, key);
            return;
        }
        float progress = Math.max(0.0f, Math.min(1.0f, (float)left / (float)total));
        BossBar bar = key.equals("Illusion Ability") ? BossBarManager.getOrCreate(player, key, NamedTextColor.RED, TextDecoration.ITALIC, TextDecoration.State.FALSE) : (key.equals("Enderman Teleport") ? BossBarManager.getOrCreate(player, key, NamedTextColor.DARK_PURPLE, TextDecoration.ITALIC, TextDecoration.State.FALSE) : (key.equals("Holy Lance") ? BossBarManager.getOrCreate(player, key, NamedTextColor.GOLD, TextDecoration.BOLD, TextDecoration.State.TRUE) : (key.equals("Scorching Blade") ? BossBarManager.getOrCreate(player, key, NamedTextColor.GOLD, TextDecoration.BOLD, TextDecoration.State.TRUE) : (key.equals("Command Of Ice") ? BossBarManager.getOrCreate(player, key, NamedTextColor.AQUA, TextDecoration.BOLD, TextDecoration.State.FALSE) : (key.equals("Scythe Throw") ? BossBarManager.getOrCreate(player, key, NamedTextColor.AQUA, TextDecoration.BOLD, TextDecoration.State.FALSE) : (key.equals("Bone Cage") ? BossBarManager.getOrCreate(player, key, NamedTextColor.WHITE, TextDecoration.BOLD, TextDecoration.State.TRUE) : (key.equals("Skeletal Leap") ? BossBarManager.getOrCreate(player, key, NamedTextColor.WHITE, TextDecoration.BOLD, TextDecoration.State.TRUE) : BossBarManager.getOrCreate(player, key, NamedTextColor.YELLOW, TextDecoration.BOLD, TextDecoration.State.TRUE))))))));
        bar.progress(progress);
    }
}


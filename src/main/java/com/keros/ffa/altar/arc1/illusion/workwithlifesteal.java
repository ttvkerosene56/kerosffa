package com.keros.ffa.altar.arc1.illusion;

import me.libraryaddict.disguise.DisguiseAPI;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public class workwithlifesteal {
    private final Plugin plugin;

    public workwithlifesteal(Plugin plugin) {
        this.plugin = plugin;
    }

    public void start() {
        Bukkit.getScheduler().runTaskTimer(this.plugin, () -> {
            boolean lifesteal = this.plugin.getConfig().getBoolean("work-with-lifesteal");
            if (!lifesteal) {
                for (Player p : Bukkit.getOnlinePlayers()) {
                    if (DisguiseAPI.getDisguise((Entity)p) != null) {
                        String mob = DisguiseAPI.getDisguise((Entity)p).getDisguiseName().toUpperCase();
                        ConfigurationSection section = this.plugin.getConfig().getConfigurationSection(mob);
                        if (section == null) continue;
                        Integer health = section.getInt("health");
                        boolean flight = section.getBoolean("flight");
                        boolean land = section.getBoolean("SurviveOnLand");
                        boolean water = section.getBoolean("SurviveInWater");
                        p.setMaxHealth((double)health.intValue());
                        if (p.getGameMode() != GameMode.CREATIVE && p.getGameMode() != GameMode.SPECTATOR) {
                            p.setAllowFlight(flight);
                        }
                        Block feet = p.getLocation().getBlock();
                        Block head = p.getLocation().clone().add(0.0, 1.0, 0.0).getBlock();
                        if ((feet.isLiquid() || head.isLiquid()) && !water) {
                            p.damage(1.0);
                        }
                        if (feet.isLiquid() || head.isLiquid() || land) continue;
                        p.damage(1.0);
                        continue;
                    }
                    if (p.getGameMode() == GameMode.CREATIVE || p.getGameMode() == GameMode.SPECTATOR) continue;
                    p.setAllowFlight(false);
                }
            }
        }, 0L, 20L);
    }
}


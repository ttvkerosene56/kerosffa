package com.keros.ffa.altar.arc1.blood;

import com.keros.ffa.altar.CreateItems;
import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.Vector;

public class track {
    private final Plugin plugin;

    public track(Plugin plugin) {
        this.plugin = plugin;
    }

    public void start() {
        int BloodlustLevel = this.plugin.getConfig().getInt("blood-lust-level");
        Bukkit.getScheduler().runTaskTimer(this.plugin, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                ItemStack item = player.getInventory().getItemInMainHand();
                if (item.getType().equals(Material.AIR)) {
                    return;
                }
                if (!item.hasItemMeta()) {
                    return;
                }
                if (item.getItemMeta().displayName() == null) {
                    return;
                }
                String name = PlainTextComponentSerializer.plainText().serialize(item.displayName()).trim();
                if (!name.equals(PlainTextComponentSerializer.plainText().serialize(CreateItems.createBloodlust().displayName()).trim())) {
                    return;
                }
                if (BloodlustLevel < 2) {
                    return;
                }
                this.getNearbyPlayers(player, 30.0).forEach(target -> this.drawParticleLine(player, (Player)target));
            }
        }, 0L, 100L);
    }

    private List<Player> getNearbyPlayers(Player player, double radius) {
        ArrayList<Player> list = new ArrayList<Player>();
        Bukkit.getOnlinePlayers().forEach(other -> {
            if (!other.equals(player) || !(other.getLocation().distanceSquared(player.getLocation()) <= radius * radius)) {
                list.add((Player)other);
            }
        });
        return list;
    }

    private void drawParticleLine(Player from, Player to) {
        Location start = from.getEyeLocation();
        Location end = to.getEyeLocation();
        Vector direction = end.toVector().subtract(start.toVector()).normalize();
        int steps = (int)(start.distance(end) * 2.0);
        for (int i = 0; i <= steps; ++i) {
            Location point = start.clone().add(direction.clone().multiply((double)i * 0.5));
            from.getWorld().spawnParticle(Particle.DAMAGE_INDICATOR, point, 5, 0.0, 0.0, 0.0, 0.0);
        }
    }
}


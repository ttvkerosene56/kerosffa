package com.keros.ffa.altar.arc2.nightpiercer;

import com.keros.ffa.KerosFFA;
import com.keros.ffa.altar.CreateItems;
import com.keros.ffa.altar.CooldownManager;
import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.Vector;

public class biteme
implements Listener {
    private final KerosFFA plugin;

    public biteme(KerosFFA plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onRightClick(PlayerSwapHandItemsEvent e) {
        Player p = e.getPlayer();
        if (e.getOffHandItem() != null && e.getOffHandItem().hasItemMeta() && !p.isSneaking()) {
            ItemMeta itemMeta = e.getOffHandItem().getItemMeta();
            if (itemMeta.displayName() == null) {
                return;
            }
            String name = PlainTextComponentSerializer.plainText().serialize(e.getOffHandItem().displayName()).trim();
            if (!name.equals(PlainTextComponentSerializer.plainText().serialize(CreateItems.createNightPiercer().displayName()).trim())) {
                return;
            }
            boolean lifesteal = this.plugin.getConfig().getBoolean("work-with-lifesteal");
            if (lifesteal) {
                p.sendMessage(String.valueOf(ChatColor.YELLOW) + "Work with lifesteal as been enabled in the config file which disables this ability :/");
                return;
            }
            if (!CooldownManager.isOnCooldown(p.getUniqueId(), "Crimson Bite")) {
                CooldownManager.setCooldown(p.getUniqueId(), "Crimson Bite", 30L);
                e.setCancelled(true);
                p.getWorld().playSound(p.getLocation(), Sound.ENTITY_EVOKER_FANGS_ATTACK, 1.0f, 1.0f);
                this.spawnSlash(p);
                p.addScoreboardTag("crimsonbite");
                Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, () -> p.removeScoreboardTag("crimsonbite"), 200L);
                List<Player> hit = this.getPlayersInFront(p, 6.0, 2.0);
                hit.forEach(target -> {
                    if (target.getScoreboardTags().contains("vampire")) {
                        target.setMaxHealth(target.getMaxHealth() - 4.0);
                        Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, () -> target.setMaxHealth(target.getMaxHealth() + 4.0), 200L);
                    }
                    p.setMaxHealth(p.getMaxHealth() + 4.0);
                });
            }
        }
    }

    private void spawnSlash(Player player) {
        Location start = player.getEyeLocation();
        Vector direction = start.getDirection().normalize();
        for (double i = -0.6; i <= 0.6; i += 0.15) {
            Vector offset = direction.clone().rotateAroundY(i).rotateAroundX(i).multiply(4);
            Vector offset2 = direction.clone().rotateAroundY(i * -1.0).rotateAroundX(i * -1.0).multiply(4);
            Location particleLoc = start.clone().add(offset);
            Location particleLoc2 = start.clone().add(offset2);
            player.getWorld().spawnParticle(Particle.BLOCK, particleLoc, 10, 0.1, 0.1, 0.1, Material.REDSTONE_BLOCK.createBlockData());
            player.getWorld().spawnParticle(Particle.BLOCK, particleLoc2, 10, 0.1, 0.1, 0.1, Material.REDSTONE_BLOCK.createBlockData());
        }
    }

    public List<Player> getPlayersInFront(Player player, double distance, double radius) {
        ArrayList<Player> result = new ArrayList<Player>();
        Location eye = player.getEyeLocation();
        Vector direction = eye.getDirection().normalize();
        List entities = (List)player.getWorld().getNearbyEntities(eye, distance, distance, distance);
        entities.forEach(entity -> {
            Vector toTarget;
            Player target;
            if (entity instanceof Player && (target = (Player)entity) != player && !((toTarget = target.getLocation().toVector().subtract(eye.toVector())).normalize().dot(direction) < 0.7) && !(toTarget.length() > distance)) {
                result.add(target);
            }
        });
        return result;
    }
}


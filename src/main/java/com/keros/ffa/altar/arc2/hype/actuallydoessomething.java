package com.keros.ffa.altar.arc2.hype;

import com.keros.ffa.altar.CreateItems;
import java.util.List;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

public class actuallydoessomething
implements Listener {
    private final JavaPlugin plugin;

    public actuallydoessomething(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onFireDamage(EntityDamageEvent e) {
        Entity victim = e.getEntity();
        if (victim instanceof Player) {
            Player player = (Player)victim;
            EntityDamageEvent.DamageCause cause = e.getCause();
            if ((cause == EntityDamageEvent.DamageCause.FIRE || cause == EntityDamageEvent.DamageCause.FIRE_TICK || cause == EntityDamageEvent.DamageCause.LAVA) && player.getInventory().getItemInMainHand() != null && player.getInventory().getItemInMainHand().hasItemMeta() && player.getInventory().getItemInMainHand().getItemMeta().displayName() != null && player.getInventory().getItemInMainHand().getItemMeta().displayName().equals(MiniMessage.miniMessage().deserialize("<i:false><b><gradient:#FFFFFF:#D6800E:#FFFFFF>Hyperion</gradient></b>"))) {
                e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void hit(EntityDamageByEntityEvent e) {
        Entity damager = e.getDamager();
        if (damager instanceof Player) {
            Player attacker = (Player)damager;
            Entity entity = e.getEntity();
            if (entity instanceof Player) {
                Player victim = (Player)entity;
                ItemStack item = attacker.getInventory().getItemInMainHand();
                if (item != null && item.hasItemMeta()) {
                    ItemMeta meta = item.getItemMeta();
                    if (!meta.hasDisplayName()) {
                        return;
                    }
                    if (!item.isSimilar(CreateItems.createHype())) {
                        return;
                    }
                    if (victim.getScoreboardTags().contains("vampire")) {
                        victim.addScoreboardTag("hallowed");
                    }
                }
            }
        }
    }

    @EventHandler
    public void onHit(EntityDamageByEntityEvent e) {
        ItemMeta meta;
        Player attacker;
        ItemStack item;
        Entity damager = e.getDamager();
        if (damager instanceof Player && (item = (attacker = (Player)damager).getInventory().getItemInMainHand()) != null && item.hasItemMeta() && (meta = item.getItemMeta()).hasDisplayName()) {
            String name = PlainTextComponentSerializer.plainText().serialize(item.displayName()).trim();
            if (!name.equals(PlainTextComponentSerializer.plainText().serialize(CreateItems.createHype().displayName()).trim())) {
                return;
            }
            if (attacker.getScoreboardTags().contains("Scorching")) {
                attacker.removeScoreboardTag("Scorching");
                World world = attacker.getWorld();
                Location origin = attacker.getLocation().add(0.0, 1.2, 0.0);
                Vector forward = origin.getDirection().normalize();
                double radius = 5.0;
                double arcAngle = 1.5707963267948966;
                int points = 20;
                for (int i = 0; i < points; ++i) {
                    double angle = -arcAngle / 2.0 + arcAngle / (double)points * (double)i;
                    Vector rotated = this.rotateY(forward.clone(), angle).multiply(radius);
                    Location point = origin.clone().add(rotated);
                    world.spawnParticle(Particle.FLAME, point, 15, 0.1, 0.1, 0.1, 0.02);
                    world.spawnParticle(Particle.LAVA, point, 3, 0.1, 0.1, 0.1, 0.0);
                    world.playSound(point, Sound.ITEM_FIRECHARGE_USE, 0.4f, 1.3f);
                    Block block = point.getBlock();
                    if (block.getType() != Material.AIR) continue;
                    block.setType(Material.LAVA);
                    Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, () -> {
                        if (block.getType() == Material.LAVA) {
                            block.setType(Material.AIR);
                        }
                    }, 8L);
                    List entities = (List)world.getNearbyEntities(point, 0.8, 1.0, 0.8);
                    entities.forEach(entity -> {
                        if (entity instanceof LivingEntity) {
                            LivingEntity target = (LivingEntity)entity;
                            target.damage(6.0, (Entity)attacker);
                            target.setFireTicks(60);
                        }
                    });
                }
            }
        }
    }

    private Vector rotateY(Vector v, double angle) {
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        double x = v.getX() * cos - v.getZ() * sin;
        double z = v.getX() * sin + v.getZ() * cos;
        return new Vector(x, v.getY(), z);
    }
}


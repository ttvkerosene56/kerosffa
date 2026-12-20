package com.keros.ffa.altar.arc2.hype;

import com.keros.ffa.KerosFFA;
import com.keros.ffa.altar.CreateItems;
import com.keros.ffa.altar.CooldownManager;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.RayTraceResult;

public class holylacefromsilksong
implements Listener {
    private final KerosFFA plugin;

    public holylacefromsilksong(KerosFFA plugin) {
        this.plugin = plugin;
    }

    public void strikeFromSky(Player player) {
        RayTraceResult result = player.rayTraceBlocks(100.0);
        if (result == null || result.getHitPosition() == null) {
            return;
        }
        final Location target = result.getHitPosition().toLocation(player.getWorld());
        final World world = target.getWorld();
        double radius = 0.5;
        int height = 35;
        int particlesPerStep = 30;
        this.spawnCircle(target.clone().add(0.0, 1.0, 0.0), 2.0, 200, Particle.FLAME);
        for (Entity entity : target.getWorld().getNearbyEntities(target, 3.0, 3.0, 3.0)) {
            if (!(entity instanceof LivingEntity)) continue;
            LivingEntity living = (LivingEntity)entity;
            living.damage(8.0, (Entity)player);
            living.setFireTicks(60);
            if (!living.getScoreboardTags().contains("pale") && !living.getScoreboardTags().contains("vampire")) continue;
            living.damage(2.0, (Entity)player);
        }
        target.getWorld().playSound(target, "minecraft:entity.lightning_bolt.impact", 1.0f, 1.0f);
        new BukkitRunnable(){
            int step = 0;

            public void run() {
                if (this.step > 35) {
                    this.cancel();
                    return;
                }
                double y = target.getY() + (double)this.step;
                for (int i = 0; i < 30; ++i) {
                    double angle = Math.PI * 2 * (double)i / 30.0;
                    double x = target.getX() + 0.5 * Math.cos(angle);
                    double z = target.getZ() + 0.5 * Math.sin(angle);
                    Location particleLoc = new Location(world, x, y, z);
                    world.spawnParticle(Particle.END_ROD, particleLoc, 0, 0.0, 0.0, 0.0, 0.1);
                    world.spawnParticle(Particle.FLAME, particleLoc, 0, 0.0, 0.0, 0.0, 0.05);
                }
                ++this.step;
            }
        }.runTaskTimer((Plugin)this.plugin, 0L, 1L);
    }

    private void spawnCircle(Location center, double radius, int points, Particle particle) {
        for (int i = 0; i < points; ++i) {
            double angle = Math.PI * 2 * (double)i / (double)points;
            double x = radius * Math.cos(angle);
            double z = radius * Math.sin(angle);
            Location loc = center.clone().add(x, 0.0, z);
            center.getWorld().spawnParticle(particle, loc, 1, 0.0, 0.0, 0.0, 0.0);
        }
    }

    @EventHandler
    public void onRightClick(PlayerSwapHandItemsEvent e) {
        Player p = e.getPlayer();
        if (!e.getOffHandItem().equals(ItemStack.of((Material)Material.AIR))) {
            if (!e.getOffHandItem().hasItemMeta()) {
                return;
            }
            if (e.getOffHandItem().getItemMeta().displayName() == null) {
                return;
            }
            String name = PlainTextComponentSerializer.plainText().serialize(e.getOffHandItem().displayName()).trim();
            if (!name.equals(PlainTextComponentSerializer.plainText().serialize(CreateItems.createHype().displayName()).trim())) {
                return;
            }
            if (!p.isSneaking() && !CooldownManager.isOnCooldown(p.getUniqueId(), "Holy Lance")) {
                CooldownManager.setCooldown(p.getUniqueId(), "Holy Lance", 60L);
                e.setCancelled(true);
                this.strikeFromSky(p);
            }
        }
    }
}


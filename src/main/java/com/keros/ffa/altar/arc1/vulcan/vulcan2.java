package com.keros.ffa.altar.arc1.vulcan;

import com.keros.ffa.KerosFFA;
import com.keros.ffa.altar.CreateItems;
import com.keros.ffa.altar.CooldownManager;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.SmallFireball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.util.Vector;

public class vulcan2
implements Listener {
    private final KerosFFA plugin;
    private final Set<UUID> wrathReady = new HashSet<UUID>();

    public vulcan2(KerosFFA plugin) {
        this.plugin = plugin;
    }

    private void makeCrater(Location center, int radius) {
        World world = center.getWorld();
        int cx = center.getBlockX();
        int cy = center.getBlockY();
        int cz = center.getBlockZ();
        Random random = new Random();
        for (int x = -radius; x <= radius; ++x) {
            for (int y = -2; y <= 1; ++y) {
                for (int z = -radius; z <= radius; ++z) {
                    Block block;
                    double effectiveRadius;
                    double distance = Math.sqrt(x * x + y * y + z * z);
                    if (!(distance <= (effectiveRadius = (double)radius - random.nextDouble() * 1.5)) || (block = world.getBlockAt(cx + x, cy + y, cz + z)).getType() == Material.BEDROCK || block.getType() == Material.BARRIER || block.getType() == Material.STRUCTURE_BLOCK) continue;
                    if (y < 0) {
                        if (random.nextDouble() < 0.75) {
                            block.setType(Material.MAGMA_BLOCK);
                            continue;
                        }
                        block.setType(Material.LAVA);
                        continue;
                    }
                    if (y == 0 && distance < effectiveRadius - 1.0) {
                        if (random.nextDouble() < 0.3) {
                            block.setType(Material.LAVA);
                            continue;
                        }
                        block.setType(Material.MAGMA_BLOCK);
                        continue;
                    }
                    block.setType(Material.AIR);
                }
            }
        }
        world.playSound(center, Sound.ENTITY_GENERIC_EXPLODE, 3.0f, 0.8f);
        world.playSound(center, Sound.BLOCK_LAVA_POP, 2.0f, 0.5f);
        world.playSound(center, Sound.BLOCK_LAVA_AMBIENT, 1.0f, 1.0f);
        world.spawnParticle(Particle.SMOKE, center, 50, 2.0, 2.0, 2.0, 0.05);
        world.spawnParticle(Particle.FLAME, center, 30, 1.5, 1.0, 1.5, 0.05);
        world.spawnParticle(Particle.LAVA, center, 40, 2.0, 2.0, 2.0, 0.02);
    }

    @EventHandler
    public void onProjectileHit(ProjectileHitEvent event) {
        Fireball fireball;
        ProjectileSource shot;
        Projectile hit = event.getEntity();
        if (hit instanceof Fireball && (shot = (fireball = (Fireball)hit).getShooter()) instanceof Player) {
            Player shooter = (Player)shot;
            if (fireball.getCustomName().equalsIgnoreCase("wrathfireball")) {
                Location loc = fireball.getLocation();
                Double VulcanPower = this.plugin.getConfig().getDouble("vulcan-power");
                hit.getWorld().createExplosion(loc, 0.0f, false, false, (Entity)shooter);
                List entities = (List)hit.getWorld().getNearbyEntities(loc, 2.0, 2.0, 2.0);
                entities.forEach(entity -> {
                    if (entity instanceof Player) {
                        Player player = (Player)entity;
                        player.damage(VulcanPower.doubleValue());
                    }
                });
                this.makeCrater(loc, 4);
                fireball.remove();
            }
        }
    }

    public void fireBeam(Player p) {
        Location start = p.getEyeLocation();
        Vector direction = start.getDirection().normalize();
        for (double i = 0.0; i < 10.0; i += 0.2) {
            Location point = start.clone().add(direction.clone().multiply(i));
            p.getWorld().spawnParticle(Particle.FLAME, point, 3, 1.0, 1.0, 1.0, 0.0);
            p.getWorld().spawnParticle(Particle.SOUL_FIRE_FLAME, point, 3, 1.0, 1.0, 1.0, 0.0);
        }
    }

    @EventHandler
    public void ShootCrossbow(EntityShootBowEvent e) {
        LivingEntity victim = e.getEntity();
        if (victim instanceof Player) {
            Player p = (Player)victim;
            if (e.getBow().getItemMeta().displayName() == null) {
                return;
            }
            if (!this.wrathReady.contains(p.getUniqueId())) {
                return;
            }
            String name = PlainTextComponentSerializer.plainText().serialize(e.getBow().displayName());
            if (!name.equals(PlainTextComponentSerializer.plainText().serialize(CreateItems.createVulcanCrossbow().displayName()))) {
                return;
            }
            e.setCancelled(true);
            SmallFireball fireball = (SmallFireball)p.launchProjectile(SmallFireball.class);
            fireball.setVelocity(p.getLocation().getDirection().multiply(2));
            fireball.setYield(0.0f);
            fireball.setIsIncendiary(false);
            fireball.setCustomName("WrathFireball");
            fireball.setCustomNameVisible(false);
            fireball.setSilent(true);
            fireball.setGravity(false);
            p.getWorld().playSound(p.getLocation(), Sound.ENTITY_ENDER_DRAGON_HURT, 1.0f, 1.0f);
            this.fireBeam(p);
            this.wrathReady.remove(p.getUniqueId());
        }
    }

    @EventHandler
    public void onRightClick(PlayerInteractEvent e) {
        Player p = e.getPlayer();
        if ((e.getAction() == Action.RIGHT_CLICK_AIR || e.getAction() == Action.RIGHT_CLICK_BLOCK) && p.isSneaking() && e.hasItem() && e.getItem().hasItemMeta()) {
            String name = PlainTextComponentSerializer.plainText().serialize(e.getItem().displayName());
            if (!name.equals(PlainTextComponentSerializer.plainText().serialize(CreateItems.createVulcanCrossbow().displayName()))) {
                return;
            }
            if (!CooldownManager.isOnCooldown(p.getUniqueId(), "Vulcan's Wrath")) {
                this.wrathReady.add(p.getUniqueId());
                CooldownManager.setCooldown(p.getUniqueId(), "Vulcan's Wrath", 45L);
            }
        }
    }
}


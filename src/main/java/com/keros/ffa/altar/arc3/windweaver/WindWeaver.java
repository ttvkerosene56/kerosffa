package com.keros.ffa.altar.arc3.windweaver;

import com.keros.ffa.KerosFFA;
import com.keros.ffa.altar.CreateItems;
import com.keros.ffa.altar.CooldownManager;
import java.util.UUID;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarFlag;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class WindWeaver
implements Listener {
    private final KerosFFA instance;

    public WindWeaver(KerosFFA instance) {
        this.instance = instance;
    }

    @EventHandler
    public void rclick(PlayerSwapHandItemsEvent e) {
        Player player = e.getPlayer();
        if (player.getInventory().getItemInMainHand().getItemMeta() == null) {
            return;
        }
        if (!player.getInventory().getItemInMainHand().displayName().equals(CreateItems.createWind().displayName())) {
            return;
        }
        String name = PlainTextComponentSerializer.plainText().serialize(player.getInventory().getItemInMainHand().displayName());
        if (!name.equals(PlainTextComponentSerializer.plainText().serialize(CreateItems.createWind().displayName()))) {
            return;
        }
        if (player.isSneaking()) {
            if (!CooldownManager.isOnCooldown(player.getUniqueId(), "Windweaver Gust")) {
                this.startChargeAttack(player);
                e.setCancelled(true);
                player.swingHand(EquipmentSlot.HAND);
            }
        } else if (!CooldownManager.isOnCooldown(player.getUniqueId(), "Wind Leap")) {
            CooldownManager.setCooldown(player.getUniqueId(), "Wind Leap", 15L);
            this.miniDash(player);
            e.setCancelled(true);
            player.swingHand(EquipmentSlot.HAND);
        }
    }

    public void miniDash(Player player) {
        World world = player.getWorld();
        Location startLoc = player.getLocation();
        Vector direction = startLoc.getDirection();
        direction.setY(0.3);
        direction.normalize();
        player.setVelocity(direction.multiply(1.2));
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 40, 3));
        world.spawnParticle(Particle.GUST, startLoc, 3, 0.2, 0.2, 0.2, 0.0);
    }

    public void startChargeAttack(final Player player) {
        final UUID playerId = player.getUniqueId();
        if (CooldownManager.isCharging(playerId)) {
            return;
        }
        if (!player.isSneaking()) {
            return;
        }
        CooldownManager.startCharge(playerId, 7L);
        final BossBar bar = Bukkit.createBossBar((String)(String.valueOf(ChatColor.WHITE) + String.valueOf(ChatColor.BOLD) + "CHARGING"), (BarColor)BarColor.RED, (BarStyle)BarStyle.SOLID, (BarFlag[])new BarFlag[0]);
        bar.setProgress(0.0);
        bar.addPlayer(player);
        new BukkitRunnable(){
            public void run() {
                if (!player.isOnline()) {
                    bar.removePlayer(player);
                    CooldownManager.cancelCharge(playerId);
                    this.cancel();
                    return;
                }
                if (!player.isSneaking()) {
                    bar.removePlayer(player);
                    WindWeaver.this.releaseChargeAttack(player, CooldownManager.getChargeProgress(playerId));
                    CooldownManager.cancelCharge(playerId);
                    this.cancel();
                    return;
                }
                double progress = CooldownManager.getChargeProgress(playerId);
                bar.setProgress(progress);
            }
        }.runTaskTimer((Plugin)this.instance, 0L, 2L);
    }

    private void releaseChargeAttack(Player player, double chargePercent) {
        Location center = player.getLocation().add(0.0, 1.0, 0.0);
        World world = center.getWorld();
        if (world == null) {
            return;
        }
        double minRadius = 2.0;
        double maxRadius = 5.0;
        int maxRings = 5;
        int rings = (int)(1.0 + chargePercent * (double)(maxRings - 1));
        int particlesPerRing = 20 + (int)(chargePercent * 30.0);
        for (int r = 0; r < rings; ++r) {
            double ringRadius = minRadius + (double)r * (maxRadius - minRadius) / (double)rings;
            for (int i = 0; i < particlesPerRing; ++i) {
                double angle = Math.PI * 2 * (double)i / (double)particlesPerRing;
                double x = center.getX() + Math.cos(angle) * ringRadius;
                double z = center.getZ() + Math.sin(angle) * ringRadius;
                double y = center.getY();
                Location loc = new Location(world, x, y, z);
                world.spawnParticle(Particle.DUST, loc, 1, 0.05, 0.05, 0.05, 0.0, new Particle.DustOptions(Color.fromRGB((int)255, (int)255, (int)255), 1.0f));
            }
        }
        double knockbackRadius = maxRadius;
        double baseDamage = 15.0 + chargePercent * 15.0;
        for (Entity entity : world.getNearbyEntities(center, knockbackRadius, knockbackRadius, knockbackRadius)) {
            if (!(entity instanceof LivingEntity)) continue;
            LivingEntity target = (LivingEntity)entity;
            if (entity == player) continue;
            Vector knockback = target.getLocation().toVector().subtract(center.toVector()).normalize();
            knockback.setY(0.4 + chargePercent * 0.2);
            double knockbackStrength = 0.8 + chargePercent * 1.7;
            target.setVelocity(knockback.multiply(knockbackStrength));
            target.damage(baseDamage, (Entity)player);
        }
        long cooldownSeconds = 15L + (long)(chargePercent * 15.0);
        CooldownManager.setCooldown(player.getUniqueId(), "Windweaver Gust", cooldownSeconds);
    }
}


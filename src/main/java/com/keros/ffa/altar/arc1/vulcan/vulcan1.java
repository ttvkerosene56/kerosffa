package com.keros.ffa.altar.arc1.vulcan;

import com.keros.ffa.altar.CreateItems;
import java.util.HashSet;
import java.util.Set;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.util.Vector;

public class vulcan1
implements Listener {
    private final JavaPlugin plugin;
    private final Set<Arrow> ignoreShieldArrows = new HashSet<Arrow>();

    public vulcan1(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onCrossbowShoot(EntityShootBowEvent event) {
        LivingEntity hit = event.getEntity();
        if (hit instanceof Player) {
            ItemStack bow;
            Player victim = (Player)hit;
            if (event.getBow() != null && (bow = event.getBow()).hasItemMeta() && bow.getItemMeta().hasDisplayName()) {
                String name = PlainTextComponentSerializer.plainText().serialize(bow.displayName()).trim();
                if (!name.equals(PlainTextComponentSerializer.plainText().serialize(CreateItems.createVulcanCrossbow().displayName()).trim())) {
                    return;
                }
                event.setCancelled(true);
                victim.getWorld().playSound(victim.getLocation(), Sound.ENTITY_ENDER_DRAGON_HURT, 1.0f, 1.0f);
                this.fireBeam(victim);
                this.shootTripleArrow(victim);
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

    private void shootTripleArrow(Player player) {
        Location eye = player.getEyeLocation();
        Vector direction = eye.getDirection().normalize();
        double spreadAngle = 5.0;
        Vector leftDir = this.rotateAroundY(direction, Math.toRadians(-spreadAngle));
        Vector rightDir = this.rotateAroundY(direction, Math.toRadians(spreadAngle));
        this.shootArrow(player, direction, true);
        this.shootArrow(player, leftDir, false);
        this.shootArrow(player, rightDir, false);
    }

    private void shootArrow(Player shooter, Vector direction, boolean onFire) {
        Location spawn = shooter.getEyeLocation().add(direction);
        Arrow arrow = shooter.getWorld().spawnArrow(spawn, direction, 3.0f, 0.0f);
        arrow.setShooter((ProjectileSource)shooter);
        arrow.setCritical(true);
        arrow.setPickupStatus(AbstractArrow.PickupStatus.DISALLOWED);
        this.ignoreShieldArrows.add(arrow);
        if (onFire) {
            arrow.setFireTicks(1000);
        }
    }

    private Vector rotateAroundY(Vector v, double angle) {
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        double x = v.getX() * cos - v.getZ() * sin;
        double z = v.getX() * sin + v.getZ() * cos;
        return new Vector(x, v.getY(), z);
    }

    @EventHandler
    public void onArrowHit(EntityDamageByEntityEvent event) {
        Arrow arrow;
        Entity hit = event.getDamager();
        if (hit instanceof Arrow && this.ignoreShieldArrows.contains(arrow = (Arrow)hit)) {
            this.ignoreShieldArrows.remove(arrow);
            if (event.getEntity() instanceof Player) {
                event.setDamage(event.getFinalDamage());
                event.setCancelled(false);
                int VulcanArrowBonusDamage = this.plugin.getConfig().getInt("vulcan-arrow-damage");
                if (event.getEntity() instanceof LivingEntity) {
                    LivingEntity living = (LivingEntity)event.getEntity();
                    living.damage((double)VulcanArrowBonusDamage);
                }
            }
        }
    }
}


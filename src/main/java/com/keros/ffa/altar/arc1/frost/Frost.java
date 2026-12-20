package com.keros.ffa.altar.arc1.frost;

import com.keros.ffa.KerosFFA;
import com.keros.ffa.altar.CreateItems;
import com.keros.ffa.altar.CooldownManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class Frost
implements Listener {
    private final KerosFFA plugin;

    public Frost(KerosFFA plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onProjectileHit(ProjectileHitEvent event) {
        if (event.getEntityType() != EntityType.SNOWBALL) {
            return;
        }
        Snowball snowball = (Snowball)event.getEntity();
        if (!snowball.getCustomName().equals("frosticecube")) {
            return;
        }
        double scythePower = this.plugin.getConfig().getDouble("scythe-power");
        Block hitBlock = event.getHitBlock();
        Entity hitEntity = event.getHitEntity();
        Location center = null;
        if (hitBlock != null) {
            center = hitBlock.getLocation();
        } else if (hitEntity != null) {
            center = hitEntity.getLocation();
        }
        if (center == null || center.getWorld() == null) {
            return;
        }
        List nearby = (List)center.getWorld().getNearbyEntities(center, 1.0, 1.0, 1.0);
        nearby.forEach(entity -> {
            if (entity instanceof Player) {
                Player player = (Player)entity;
                player.damage(scythePower);
            }
        });
        center.getWorld().createExplosion(center, 0.0f, false, false);
        center.getWorld().spawnParticle(Particle.SNOWFLAKE, center.clone().add(0.0, 2.0, 0.0), 20, 0.1, 0.1, 0.1);
    }

    public void snowBallsAbility(final Player player) {
        final Location headLoc = player.getEyeLocation().add(0.0, 0.5, 0.0);
        final Vector[] offsets = new Vector[]{new Vector(-1.5, 0.0, 0.0), new Vector(0, 0, 0), new Vector(1.5, 0.0, 0.0)};
        final ArrayList<Snowball> snowballs = new ArrayList<Snowball>();
        new BukkitRunnable(){
            int index = 0;

            public void run() {
                if (this.index >= offsets.length) {
                    if (snowballs.isEmpty()) {
                        return;
                    }
                    new BukkitRunnable(){

                        public void run() {
                            boolean allDead = true;
                            Vector playerForward = player.getLocation().getDirection().normalize();
                            Snowball center = (Snowball)snowballs.get(1);
                            for (Snowball sb : snowballs) {
                                if (sb.isDead()) continue;
                                allDead = false;
                                Vector forward = playerForward.clone().multiply(1.0);
                                if (sb != center) {
                                    Vector toCenter = center.getLocation().toVector().subtract(sb.getLocation().toVector()).normalize();
                                    forward.add(toCenter.multiply(0.2));
                                }
                                sb.setVelocity(forward);
                                sb.getWorld().spawnParticle(Particle.SNOWFLAKE, sb.getLocation(), 2, 0.1, 0.1, 0.1, 0.01);
                            }
                            if (allDead) {
                                this.cancel();
                            }
                        }
                    }.runTaskTimer((Plugin)Frost.this.plugin, 0L, 1L);
                    this.cancel();
                    return;
                }
                final Vector offset = offsets[this.index];
                final Snowball snowball = (Snowball)player.getWorld().spawn(headLoc.clone(), Snowball.class);
                snowball.setCustomName("customSnowball");
                snowball.setCustomNameVisible(false);
                snowball.setGravity(false);
                ItemStack snow = new ItemStack(Material.SNOWBALL);
                ItemMeta meta = snow.getItemMeta();
                meta.setCustomModelData(Integer.valueOf(1));
                snow.setItemMeta(meta);
                snowball.setItem(snow);
                snowballs.add(snowball);
                new BukkitRunnable(){
                    int ticks = 0;
                    final int maxTicks = 20;

                    public void run() {
                        if (snowball.isDead()) {
                            this.cancel();
                            return;
                        }
                        Vector right = player.getLocation().getDirection().crossProduct(new Vector(0, 1, 0)).normalize();
                        Location target = player.getEyeLocation().add(0.0, 2.0, 0.0).add(right.multiply(offset.getX()));
                        Vector dir = target.toVector().subtract(snowball.getLocation().toVector()).normalize().multiply(0.2);
                        snowball.setVelocity(dir);
                        snowball.getWorld().spawnParticle(Particle.SNOWFLAKE, snowball.getLocation(), 2, 0.1, 0.1, 0.1, 0.01);
                        if (snowball.getLocation().distance(target) < 0.1 || this.ticks++ > 20) {
                            snowball.setVelocity(new Vector(0, 0, 0));
                            this.cancel();
                        }
                    }
                }.runTaskTimer((Plugin)Frost.this.plugin, 0L, 1L);
                ++this.index;
            }
        }.runTaskTimer((Plugin)this.plugin, 0L, 10L);
    }

    @EventHandler
    public void onSnowballHit(ProjectileHitEvent event) {
        if (!(event.getEntity() instanceof Snowball)) {
            return;
        }
        Snowball sb = (Snowball)event.getEntity();
        if (sb.getCustomName() == null || !sb.getCustomName().equals("customSnowball")) {
            return;
        }
        Random random = new Random();
        Location baseLocation = sb.getLocation().clone().add(0.5, 0.5, 0.5);
        for (int i = 0; i < 100; ++i) {
            double offsetX = (random.nextDouble() - 0.5) * 4.0;
            double offsetY = (random.nextDouble() - 0.5) * 4.0;
            double offsetZ = (random.nextDouble() - 0.5) * 4.0;
            Location particleLoc = baseLocation.clone().add(offsetX, offsetY, offsetZ);
            sb.getWorld().spawnParticle(Particle.BLOCK, particleLoc, 1, 0.0, 0.0, 0.0, 0.0, Material.LIGHT_BLUE_CONCRETE.createBlockData());
        }
    }

    @EventHandler
    public void onRightClick(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        if (!(player.isSneaking() && event.hasItem() && event.getItem().hasItemMeta())) {
            return;
        }
        String name = PlainTextComponentSerializer.plainText().serialize(event.getItem().displayName()).trim();
        if (!name.equals(PlainTextComponentSerializer.plainText().serialize(CreateItems.createFrostScythe().displayName()).trim())) {
            return;
        }
        if (CooldownManager.isOnCooldown(player.getUniqueId(), "Command Of Ice")) {
            return;
        }
        CooldownManager.setCooldown(player.getUniqueId(), "Command Of Ice", 45L);
        this.snowBallsAbility(player);
    }
}


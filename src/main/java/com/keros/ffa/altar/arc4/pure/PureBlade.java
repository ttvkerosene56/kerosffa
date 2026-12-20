package com.keros.ffa.altar.arc4.pure;

import com.keros.ffa.KerosFFA;
import com.keros.ffa.altar.CreateItems;
import com.keros.ffa.altar.CooldownManager;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;

public class PureBlade
implements Listener {
    private final KerosFFA instance;

    public PureBlade(KerosFFA instance) {
        this.instance = instance;
    }

    @EventHandler
    public void rclick(PlayerSwapHandItemsEvent event) {
        Player p = event.getPlayer();
        if (event.getOffHandItem().getItemMeta() == null) {
            return;
        }
        String name = ((String)PlainTextComponentSerializer.plainText().serializeOrNull(event.getOffHandItem().displayName())).trim();
        if (!name.equals(PlainTextComponentSerializer.plainText().serialize(CreateItems.createPureBlade().displayName()).trim())) {
            return;
        }
        if (p.isSneaking()) {
            if (!CooldownManager.isOnCooldown(p.getUniqueId(), "Cyclone Slash")) {
                event.setCancelled(true);
                CooldownManager.setCooldown(p.getUniqueId(), "Cyclone Slash", 30L);
                this.cyclone(p);
                p.swingHand(EquipmentSlot.HAND);
            }
        } else if (!CooldownManager.isOnCooldown(p.getUniqueId(), "Shade Soul")) {
            event.setCancelled(true);
            CooldownManager.setCooldown(p.getUniqueId(), "Shade Soul", 45L);
            this.purebladeability(p);
            p.swingHand(EquipmentSlot.HAND);
        }
    }

    public void cyclone(final Player player) {
        World world = player.getWorld();
        final Location center = player.getLocation().add(0.0, 3.0, 0.0);
        center.setYaw(0.0f);
        center.setPitch(0.0f);
        ItemStack cycloneCube = new ItemStack(Material.CLAY_BALL);
        ItemMeta meta = cycloneCube.getItemMeta();
        meta.setCustomModelData(Integer.valueOf(7));
        cycloneCube.setItemMeta(meta);
        final ItemDisplay display = (ItemDisplay)world.spawn(center, ItemDisplay.class, d -> {
            d.setItemStack(cycloneCube);
            d.setGravity(false);
            d.setPersistent(true);
            d.setInvulnerable(true);
        });
        new BukkitRunnable(){
            double yawDegrees = 0.0;
            int life = 0;
            final int maxLife = 60;

            public void run() {
                if (!display.isValid() || this.life > 60) {
                    display.remove();
                    this.cancel();
                    return;
                }
                ++this.life;
                Location ploc = player.getLocation().add(0.0, 3.0, 0.0);
                ploc.setYaw(0.0f);
                ploc.setPitch(0.0f);
                display.teleport(ploc);
                this.yawDegrees += 8.0;
                float yawRad = (float)Math.toRadians(this.yawDegrees);
                Vector3f translation = new Vector3f(0.0f, 0.0f, 0.0f);
                Vector3f scale = new Vector3f(3.5f, 3.5f, 3.5f);
                AxisAngle4f rotation = new AxisAngle4f(yawRad, 0.0f, 1.0f, 0.0f);
                Transformation transform = new Transformation(translation, rotation, scale, rotation);
                display.setTransformation(transform);
                Vector direction = player.getLocation().getDirection().clone();
                direction.setY(0);
                direction.normalize().multiply(0.5);
                Vector velocity = direction.add(new Vector(0.0, player.getVelocity().getY(), 0.0));
                player.setVelocity(velocity);
                for (Entity e : center.getWorld().getNearbyEntities(center, 4.0, 4.0, 4.0)) {
                    if (!(e instanceof LivingEntity) || e.equals(player)) continue;
                    ((LivingEntity)e).damage(6.0, (Entity)player);
                }
                int radius = 3;
                World world = player.getLocation().getWorld();
                int cx = player.getLocation().getBlockX();
                int cy = player.getLocation().getBlockY();
                int cz = player.getLocation().getBlockZ();
                for (int x = -radius; x <= radius; ++x) {
                    for (int y = -radius; y <= radius; ++y) {
                        for (int z = -radius; z <= radius; ++z) {
                            Block block = world.getBlockAt(cx + x, cy + y, cz + z);
                            if (block.getType() != Material.COBWEB) continue;
                            block.breakNaturally();
                        }
                    }
                }
            }
        }.runTaskTimer((Plugin)this.instance, 0L, 1L);
    }

    private void purebladeability(final Player player) {
        Location eye = player.getEyeLocation();
        final Vector dir = eye.getDirection().normalize();
        player.playSound(player.getLocation(), Sound.ENTITY_WARDEN_SONIC_CHARGE, 1.0f, 0.7f);
        BukkitRunnable chargeTask = new BukkitRunnable(){
            int ticks = 0;

            public void run() {
                if (this.ticks >= 40) {
                    this.cancel();
                    World world = player.getWorld();
                    Location start = player.getLocation().add(dir.clone().multiply(1.2));
                    world.spawnParticle(Particle.ELECTRIC_SPARK, player.getLocation(), 1);
                    player.playSound(player.getLocation(), Sound.ENTITY_WARDEN_SONIC_BOOM, 1.0f, 0.6f);
                    final ArmorStand stand = (ArmorStand)world.spawnEntity(start, EntityType.ARMOR_STAND);
                    stand.setInvisible(true);
                    stand.setMarker(true);
                    stand.setGravity(false);
                    stand.setSilent(true);
                    stand.setInvulnerable(true);
                    ItemStack cube = new ItemStack(Material.CLAY_BALL);
                    ItemMeta cubeMeta = cube.getItemMeta();
                    cubeMeta.setCustomModelData(Integer.valueOf(6));
                    cube.setItemMeta(cubeMeta);
                    stand.getEquipment().setHelmet(cube);
                    final double speed = 1.6;
                    final int maxLifeTicks = 13;
                    new BukkitRunnable(){
                        int life = 0;

                        public void run() {
                            if (!stand.isValid() || this.life > maxLifeTicks) {
                                stand.remove();
                                this.cancel();
                                return;
                            }
                            Location eye = player.getEyeLocation();
                            Vector dir = eye.getDirection().normalize();
                            Vector velocity = dir.clone().multiply(speed);
                            stand.teleport(stand.getLocation().add(velocity));
                            ++this.life;
                            for (Entity e : stand.getNearbyEntities(2.5, 2.5, 2.5)) {
                                if (!(e instanceof LivingEntity) || e.equals(player)) continue;
                                LivingEntity target = (LivingEntity)e;
                                target.damage(14.0, (Entity)player);
                                target.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 100, 0));
                                target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 100, 1));
                            }
                        }
                    }.runTaskTimer((Plugin)PureBlade.this.instance, 0L, 1L);
                    return;
                }
                World world = player.getWorld();
                Location base = player.getLocation().add(0.0, 0.0, 0.0);
                ItemStack miniCube = new ItemStack(Material.CLAY_BALL);
                ItemMeta meta = miniCube.getItemMeta();
                meta.setCustomModelData(Integer.valueOf(6));
                miniCube.setItemMeta(meta);
                for (int i = 0; i < 4; ++i) {
                    final ArmorStand particle = (ArmorStand)world.spawnEntity(base, EntityType.ARMOR_STAND);
                    particle.setInvisible(true);
                    particle.setMarker(true);
                    particle.setGravity(false);
                    particle.setSilent(true);
                    particle.setInvulnerable(true);
                    particle.setSmall(true);
                    particle.getEquipment().setHelmet(miniCube);
                    final Vector offset = new Vector((Math.random() - 0.5) * 0.3, (Math.random() - 0.5) * 0.2, (Math.random() - 0.5) * 0.3);
                    new BukkitRunnable(){
                        int life = 0;

                        public void run() {
                            if (!particle.isValid() || this.life > 6) {
                                particle.remove();
                                this.cancel();
                                return;
                            }
                            particle.teleport(particle.getLocation().add(offset));
                            ++this.life;
                        }
                    }.runTaskTimer((Plugin)PureBlade.this.instance, 0L, 1L);
                }
                this.ticks += 4;
            }
        };
        chargeTask.runTaskTimer((Plugin)this.instance, 0L, 4L);
    }
}


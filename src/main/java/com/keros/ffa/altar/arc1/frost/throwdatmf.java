package com.keros.ffa.altar.arc1.frost;

import com.keros.ffa.KerosFFA;
import com.keros.ffa.altar.CreateItems;
import com.keros.ffa.altar.CooldownManager;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.scheduler.BukkitRunnable;

public class throwdatmf
implements Listener {
    private final KerosFFA plugin;

    public throwdatmf(KerosFFA plugin) {
        this.plugin = plugin;
    }

    private void applyPowderedSnowFreeze(Player victim) {
        int currentTicks = victim.getFreezeTicks();
        int maxTicks = victim.getMaxFreezeTicks();
        int addTicks = 200;
        victim.setFreezeTicks(Math.min(currentTicks + addTicks, maxTicks));
        victim.getWorld().playSound(victim.getLocation(), Sound.BLOCK_SNOW_HIT, 1.0f, 1.0f);
    }

    @EventHandler
    public void Prohectilehit(ProjectileHitEvent e) {
        if (e.getEntityType() == EntityType.SNOWBALL) {
            Snowball snowball = (Snowball)e.getEntity();
            Entity hit = e.getHitEntity();
            if (hit instanceof Player) {
                final Player target = (Player)hit;
                if (snowball.getCustomName().equalsIgnoreCase("frostp")) {
                    int durationTicks = 160;
                    target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 160, 2, true, false));
                    target.getWorld().playSound(target.getLocation(), Sound.ENTITY_SKELETON_CONVERTED_TO_STRAY, 1.0f, 1.0f);
                    this.applyPowderedSnowFreeze(target);
                    new BukkitRunnable(){
                        int ticksPassed = 0;

                        public void run() {
                            if (this.ticksPassed < 160 && !target.isDead()) {
                                target.getWorld().spawnParticle(Particle.SNOWFLAKE, target.getLocation().add(0.0, 1.0, 0.0), 5, 0.2, 0.2, 0.2);
                                ++this.ticksPassed;
                            } else {
                                this.cancel();
                            }
                        }
                    }.runTaskTimer((Plugin)this.plugin, 0L, 1L);
                }
            }
        }
    }

    @EventHandler
    public void onRightClick(PlayerItemConsumeEvent e) {
        Player p = e.getPlayer();
        String name = PlainTextComponentSerializer.plainText().serialize(e.getItem().displayName()).trim();
        if (!name.equals(PlainTextComponentSerializer.plainText().serialize(CreateItems.createFrostScythe().displayName()).trim())) {
            return;
        }
        e.setCancelled(true);
        if (!p.isSneaking() && !CooldownManager.isOnCooldown(p.getUniqueId(), "Scythe Throw")) {
            CooldownManager.setCooldown(p.getUniqueId(), "Scythe Throw", 30L);
            ItemStack FrostItem = new ItemStack(Material.NETHERITE_AXE);
            ItemMeta FrostMeta2 = FrostItem.getItemMeta();
            FrostMeta2.setCustomModelData(Integer.valueOf(2));
            FrostItem.setItemMeta(FrostMeta2);
            Snowball sb = (Snowball)p.launchProjectile(Snowball.class);
            sb.setShooter((ProjectileSource)p);
            sb.setItem(FrostItem);
            sb.setCustomName("frostP");
            sb.setCustomNameVisible(false);
            sb.setVelocity(p.getLocation().getDirection().multiply(2));
        }
    }
}


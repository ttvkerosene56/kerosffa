package com.keros.ffa.altar.arc1.blood;

import com.keros.ffa.KerosFFA;
import com.keros.ffa.altar.CreateItems;
import com.keros.ffa.altar.CooldownManager;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class upgrad
implements Listener {
    private final KerosFFA plugin;
    private final Set<Player> invisiblePlayers = new HashSet<Player>();
    private final Random random = new Random();

    public upgrad(KerosFFA plugin) {
        this.plugin = plugin;
    }

    public void shootBloodChain(Player caster) {
        Location start = caster.getEyeLocation();
        Vector direction = start.getDirection().normalize();
        double maxDistance = 20.0;
        double step = 0.5;
        for (double i = 0.0; i < maxDistance; i += step) {
            Location point = start.clone().add(direction.clone().multiply(i));
            caster.getWorld().spawnParticle(Particle.DRIPPING_LAVA, point, 5, 0.0, 0.0, 0.0, 0.0);
            caster.getWorld().getNearbyEntities(point, 1.0, 1.0, 1.0).forEach(entity -> {
                if (entity instanceof LivingEntity) {
                    LivingEntity target = (LivingEntity)entity;
                    if (target != caster) {
                        this.pullEntityToPlayer(caster, target);
                    }
                    return;
                }
            });
        }
    }

    private void pullEntityToPlayer(Player caster, LivingEntity target) {
        Vector pull = caster.getLocation().toVector().subtract(target.getLocation().toVector()).normalize();
        target.setVelocity(pull.multiply(3));
        caster.getWorld().playSound(target.getLocation(), Sound.ENTITY_ZOMBIE_INFECT, 1.0f, 0.8f);
    }

    @EventHandler
    public void onRightClick2(PlayerInteractEvent e) {
        Player p = e.getPlayer();
        int BloodlustLevel = this.plugin.getConfig().getInt("blood-lust-level");
        if ((e.getAction() == Action.RIGHT_CLICK_AIR || e.getAction() == Action.RIGHT_CLICK_BLOCK) && p.isSneaking() && BloodlustLevel >= 5 && e.hasItem() && e.getItem().hasItemMeta()) {
            String name = PlainTextComponentSerializer.plainText().serialize(e.getItem().displayName());
            if (!name.equals(PlainTextComponentSerializer.plainText().serialize(CreateItems.createBloodlust().displayName()))) {
                return;
            }
            if (!CooldownManager.isOnCooldown(p.getUniqueId(), "Blood Hook")) {
                CooldownManager.setCooldown(p.getUniqueId(), "Blood Hook", 30L);
                this.shootBloodChain(p);
            }
        }
    }

    @EventHandler
    public void lclick(PlayerInteractEvent e) {
        Player p = e.getPlayer();
        int BloodlustLevel = this.plugin.getConfig().getInt("blood-lust-level");
        if ((e.getAction() == Action.LEFT_CLICK_BLOCK || e.getAction() == Action.LEFT_CLICK_AIR) && p.isSneaking() && e.hasItem() && e.getItem().hasItemMeta()) {
            String name = PlainTextComponentSerializer.plainText().serialize(e.getItem().displayName());
            if (!name.equals(PlainTextComponentSerializer.plainText().serialize(CreateItems.createBloodlust().displayName()))) {
                return;
            }
            p.sendActionBar(String.valueOf(ChatColor.RED) + "Bloodlust is on " + BloodlustLevel + " kill(s).");
        }
    }

    @EventHandler
    public void death(PlayerDeathEvent e) {
        Player victim = e.getEntity();
        Player killer = victim.getKiller();
        if (killer == null) {
            return;
        }
        String name = PlainTextComponentSerializer.plainText().serialize(killer.getInventory().getItemInMainHand().displayName());
        if (!name.equals(PlainTextComponentSerializer.plainText().serialize(CreateItems.createBloodlust().displayName()))) {
            return;
        }
        int BloodlustLevel = this.plugin.getConfig().getInt("blood-lust-level");
        this.plugin.getConfig().set("blood-lust-level", (++BloodlustLevel));
        this.plugin.saveConfig();
    }

    public void disableplayers(Player player) {
        this.invisiblePlayers.add(player);
        Bukkit.getOnlinePlayers().forEach(plr -> {
            if (!plr.equals(player)) {
                plr.hidePlayer((Plugin)this.plugin, player);
            }
        });
        Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, () -> {
            this.invisiblePlayers.remove(player);
            Bukkit.getOnlinePlayers().forEach(plr -> {
                if (!plr.equals(player)) {
                    plr.showPlayer((Plugin)this.plugin, player);
                }
            });
        }, 200L);
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        Entity victim = event.getEntity();
        if (victim instanceof Player && this.invisiblePlayers.contains(victim)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onHit(EntityDamageByEntityEvent event) {
        Entity attacker = event.getDamager();
        if (attacker instanceof Player && this.invisiblePlayers.contains(attacker)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEntityEvent event) {
        if (this.invisiblePlayers.contains(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void move(PlayerMoveEvent event) {
        if (this.invisiblePlayers.contains(event.getPlayer())) {
            event.getPlayer().getWorld().spawnParticle(Particle.CRIMSON_SPORE, event.getPlayer().getLocation(), 20);
        }
    }

    @EventHandler
    public void onRightClick(PlayerInteractEvent e) {
        Player p = e.getPlayer();
        int BloodlustLevel = this.plugin.getConfig().getInt("blood-lust-level");
        if ((e.getAction() == Action.RIGHT_CLICK_AIR || e.getAction() == Action.RIGHT_CLICK_BLOCK) && !p.isSneaking() && BloodlustLevel >= 3 && e.hasItem() && e.getItem().hasItemMeta()) {
            ItemMeta itemMeta = e.getItem().getItemMeta();
            String name = PlainTextComponentSerializer.plainText().serialize(e.getItem().displayName());
            if (!name.equals(PlainTextComponentSerializer.plainText().serialize(CreateItems.createBloodlust().displayName()))) {
                return;
            }
            if (!CooldownManager.isOnCooldown(p.getUniqueId(), "Blood Trail")) {
                CooldownManager.setCooldown(p.getUniqueId(), "Blood Trail", 60L);
                this.disableplayers(p);
                p.getWorld().playSound(p.getLocation(), Sound.ENTITY_MAGMA_CUBE_DEATH, 1.0f, 1.0f);
            }
        }
    }

    public void bleed(final Player player, final double damage) {
        final int BleedTime = this.plugin.getConfig().getInt("bleed-time");
        CooldownManager.setCooldown(player.getUniqueId(), "BLEEDING", BleedTime);
        new BukkitRunnable(){
            int ticks = 0;

            public void run() {
                if (player != null && player.isOnline() && !player.isDead()) {
                    player.damage(damage);
                    player.getWorld().playSound(player.getLocation(), Sound.ENTITY_MAGMA_CUBE_DEATH, 1.0f, 1.0f);
                    ++this.ticks;
                    Integer BleedTime2 = BleedTime * 2;
                    if (this.ticks >= BleedTime2) {
                        player.removeScoreboardTag("bleeding");
                        this.cancel();
                    }
                } else {
                    this.cancel();
                }
            }
        }.runTaskTimer((Plugin)this.plugin, 0L, 10L);
    }

    @EventHandler
    public void onPlayerHit(EntityDamageByEntityEvent e) {
        Player attacker;
        Entity entity;
        block7: {
            block6: {
                entity = e.getDamager();
                if (!(entity instanceof Player)) break block6;
                attacker = (Player)entity;
                entity = e.getEntity();
                if (entity instanceof Player) break block7;
            }
            return;
        }
        Player victim = (Player)entity;
        if (attacker.getInventory().getItemInMainHand().getItemMeta().displayName() == null) {
            return;
        }
        String name = PlainTextComponentSerializer.plainText().serialize(attacker.getInventory().getItemInMainHand().displayName());
        if (!name.equals(PlainTextComponentSerializer.plainText().serialize(CreateItems.createBloodlust().displayName()))) {
            return;
        }
        float BleedChance = (float)this.plugin.getConfig().getDouble("bleed-chance");
        if (this.random.nextDouble() < (double)BleedChance) {
            float BleedDamage = (float)this.plugin.getConfig().getDouble("bleed-damage");
            this.bleed(victim, BleedDamage);
            victim.addScoreboardTag("bleeding");
            victim.getWorld().spawnParticle(Particle.BLOCK, victim.getLocation(), 20, 0.5, 0.5, 0.5, Material.REDSTONE_BLOCK.createBlockData());
        }
    }
}


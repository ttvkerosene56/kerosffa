package com.keros.ffa.altar.arc2.nightpiercer;

import com.keros.ffa.KerosFFA;
import com.keros.ffa.altar.CreateItems;
import com.keros.ffa.altar.CooldownManager;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Bat;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class batgobrrr
implements Listener {
    private final KerosFFA plugin;
    private final Set<Player> invisiblePlayers = new HashSet<Player>();

    public batgobrrr(KerosFFA plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onRightClick(PlayerSwapHandItemsEvent e) {
        Player p = e.getPlayer();
        if (!e.getOffHandItem().equals(ItemStack.of((Material)Material.AIR)) && e.getOffHandItem().hasItemMeta() && p.isSneaking()) {
            String name = PlainTextComponentSerializer.plainText().serialize(e.getOffHandItem().displayName()).trim();
            if (!name.equals(PlainTextComponentSerializer.plainText().serialize(CreateItems.createNightPiercer().displayName()).trim())) {
                return;
            }
            if (!CooldownManager.isOnCooldown(p.getUniqueId(), "Transform")) {
                CooldownManager.setCooldown(p.getUniqueId(), "Transform", 30L);
                e.setCancelled(true);
                this.batDash(p, this.plugin, 3, 0.8);
                p.getWorld().playSound(p.getLocation(), Sound.ENTITY_BAT_LOOP, 1.0f, 1.0f);
                this.makePlayerCompletelyInvisible(p);
            }
        }
    }

    public void batDash(final Player player, JavaPlugin plugin, int seconds, final double speed) {
        final int ticks = seconds * 20;
        final ArrayList<Bat> bats = new ArrayList<Bat>();
        new BukkitRunnable(){
            int timeLeft;
            {
                this.timeLeft = ticks;
            }

            public void run() {
                if (this.timeLeft > 0 && player.isOnline()) {
                    Vector direction = player.getLocation().getDirection().normalize();
                    player.setVelocity(direction.multiply(speed));
                    player.setFallDistance(0.0f);
                    player.setNoDamageTicks(5);
                    player.getWorld().spawnParticle(Particle.SMOKE, player.getLocation(), 10, 0.3, 0.3, 0.3, 0.0);
                    if (bats.isEmpty()) {
                        for (int i = 0; i < 6; ++i) {
                            Location batLoc = player.getLocation();
                            Bat bat = (Bat)player.getWorld().spawn(batLoc, Bat.class);
                            bat.setSilent(true);
                            bat.setAI(false);
                            bat.setInvulnerable(true);
                            bat.setGravity(false);
                            bat.setRemoveWhenFarAway(false);
                            bats.add(bat);
                        }
                    }
                    for (Bat bat : bats) {
                        Location batLoc = player.getLocation().clone().add((Math.random() - 0.5) * 1.2, Math.random() * 1.2, (Math.random() - 0.5) * 1.2);
                        bat.teleport(batLoc);
                    }
                    --this.timeLeft;
                } else {
                    for (Bat bat : bats) {
                        if (bat.isDead()) continue;
                        bat.remove();
                    }
                    bats.clear();
                    this.cancel();
                }
            }
        }.runTaskTimer((Plugin)plugin, 0L, 1L);
    }

    public void makePlayerCompletelyInvisible(Player player) {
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
        }, 60L);
    }
}


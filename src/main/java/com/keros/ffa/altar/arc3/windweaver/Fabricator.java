package com.keros.ffa.altar.arc3.windweaver;

import com.keros.ffa.KerosFFA;
import com.keros.ffa.altar.CreateItems;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarFlag;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class Fabricator
implements Listener {
    private static ItemDisplay bossDisplay;
    private static BossBar bossBar;
    private static int hp;
    private static Map<UUID, Double> damageMap;
    private static ArmorStand hitbox;

    @EventHandler
    public void onBossHit(EntityDamageByEntityEvent e) {
        Entity entity = e.getEntity();
        if (!(entity instanceof ArmorStand)) {
            return;
        }
        ArmorStand stand = (ArmorStand)entity;
        if (!"fabric".equals(stand.getCustomName())) {
            return;
        }
        Entity entity2 = e.getDamager();
        if (!(entity2 instanceof Player)) {
            return;
        }
        Player player = (Player)entity2;
        e.setCancelled(true);
        this.damageBoss(player, e.getFinalDamage());
    }

    public static void beforeBoss(final Location loc, final KerosFFA instance) {
        Bukkit.broadcastMessage((String)"");
        Bukkit.broadcastMessage((String)(String.valueOf(ChatColor.DARK_GRAY) + ">> " + String.valueOf(ChatColor.GREEN) + String.valueOf(ChatColor.BOLD) + "The Windweaver Blade is being crafted!"));
        Bukkit.broadcastMessage((String)(String.valueOf(ChatColor.DARK_GRAY) + ">> " + String.valueOf(ChatColor.DARK_GREEN) + "Coordinates: " + String.valueOf(ChatColor.GREEN) + String.valueOf(ChatColor.UNDERLINE) + loc.getX() + ", " + loc.getY() + ", " + loc.getZ()));
        Bukkit.broadcastMessage((String)"");
        Bukkit.getServer().getScheduler().scheduleSyncDelayedTask((Plugin)instance, new Runnable(){

            @Override
            public void run() {
                Bukkit.broadcastMessage((String)"");
                Bukkit.broadcastMessage((String)(String.valueOf(ChatColor.DARK_GRAY) + ">> " + String.valueOf(ChatColor.GREEN) + String.valueOf(ChatColor.BOLD) + "After " + String.valueOf(ChatColor.GREEN) + String.valueOf(ChatColor.BOLD) + String.valueOf(ChatColor.UNDERLINE) + "2 minutes," + String.valueOf(ChatColor.GREEN) + String.valueOf(ChatColor.BOLD) + " the fabricator will become " + String.valueOf(ChatColor.RED) + String.valueOf(ChatColor.BOLD) + "vulnerable."));
                Bukkit.broadcastMessage((String)"");
                Bukkit.getServer().getScheduler().scheduleSyncDelayedTask((Plugin)instance, new Runnable(){

                    @Override
                    public void run() {
                        Bukkit.broadcastMessage((String)"");
                        Bukkit.broadcastMessage((String)(String.valueOf(ChatColor.DARK_GRAY) + ">> " + String.valueOf(ChatColor.GREEN) + String.valueOf(ChatColor.BOLD) + "You must deal the " + String.valueOf(ChatColor.RED) + String.valueOf(ChatColor.BOLD) + String.valueOf(ChatColor.UNDERLINE) + "most amount of damage" + String.valueOf(ChatColor.GREEN) + String.valueOf(ChatColor.BOLD) + " to the Fabricator to obtain the Windweaver."));
                        Bukkit.broadcastMessage((String)"");
                        Bukkit.getServer().getScheduler().scheduleSyncDelayedTask((Plugin)instance, new Runnable(){

                            @Override
                            public void run() {
                                Bukkit.broadcastMessage((String)"");
                                Bukkit.broadcastMessage((String)(String.valueOf(ChatColor.DARK_GRAY) + ">> " + String.valueOf(ChatColor.RED) + String.valueOf(ChatColor.BOLD) + "The Windweaver is 25% crafted"));
                                Bukkit.broadcastMessage((String)"");
                                Bukkit.getServer().getScheduler().scheduleSyncDelayedTask((Plugin)instance, new Runnable(){

                                    @Override
                                    public void run() {
                                        Bukkit.broadcastMessage((String)"");
                                        Bukkit.broadcastMessage((String)(String.valueOf(ChatColor.DARK_GRAY) + ">> " + String.valueOf(ChatColor.GOLD) + String.valueOf(ChatColor.BOLD) + "The Windweaver is 50% crafted"));
                                        Bukkit.broadcastMessage((String)"");
                                        Bukkit.getServer().getScheduler().scheduleSyncDelayedTask((Plugin)instance, new Runnable(){

                                            @Override
                                            public void run() {
                                                Bukkit.broadcastMessage((String)"");
                                                Bukkit.broadcastMessage((String)(String.valueOf(ChatColor.DARK_GRAY) + ">> " + String.valueOf(ChatColor.DARK_GREEN) + String.valueOf(ChatColor.BOLD) + "The Windweaver is 75% crafted"));
                                                Bukkit.broadcastMessage((String)"");
                                                Bukkit.getServer().getScheduler().scheduleSyncDelayedTask((Plugin)instance, new Runnable(){

                                                    @Override
                                                    public void run() {
                                                        Bukkit.broadcastMessage((String)"");
                                                        Bukkit.broadcastMessage((String)(String.valueOf(ChatColor.DARK_GRAY) + ">> " + String.valueOf(ChatColor.GREEN) + String.valueOf(ChatColor.BOLD) + "The Windweaver is 90% crafted"));
                                                        Bukkit.broadcastMessage((String)"");
                                                        Bukkit.getServer().getScheduler().scheduleSyncDelayedTask((Plugin)instance, new Runnable(){

                                                            @Override
                                                            public void run() {
                                                                Bukkit.broadcastMessage((String)"");
                                                                Bukkit.broadcastMessage((String)(String.valueOf(ChatColor.DARK_GRAY) + ">> " + String.valueOf(ChatColor.GREEN) + String.valueOf(ChatColor.BOLD) + "The Windweaver has been fabricated!"));
                                                                Bukkit.broadcastMessage((String)(String.valueOf(ChatColor.DARK_GRAY) + ">> " + String.valueOf(ChatColor.YELLOW) + String.valueOf(ChatColor.BOLD) + String.valueOf(ChatColor.UNDERLINE) + "Break the fabricator to obtain the sword!"));
                                                                Bukkit.broadcastMessage((String)"");
                                                                Fabricator.bossSpawner(loc);
                                                            }
                                                        }, 240L);
                                                    }
                                                }, 360L);
                                            }
                                        }, 600L);
                                    }
                                }, 600L);
                            }
                        }, 600L);
                    }
                }, 40L);
            }
        }, 40L);
    }

    public static void bossSpawner(Location loc) {
        hp = 15000;
        Location center = loc.clone().add(0.5, 0.0, 0.5);
        ItemStack item = new ItemStack(Material.FEATHER);
        ItemMeta meta = item.getItemMeta();
        meta.setCustomModelData(Integer.valueOf(3));
        item.setItemMeta(meta);
        hitbox = (ArmorStand)center.getWorld().spawn(center, ArmorStand.class, as -> {
            as.setInvisible(true);
            as.setGravity(false);
            as.setInvulnerable(false);
            as.setMarker(false);
            as.setSmall(false);
            as.setCustomName("fabric");
        });
        bossDisplay = (ItemDisplay)center.getWorld().spawnEntity(center, EntityType.ITEM_DISPLAY);
        bossDisplay.setItemStack(item);
        bossDisplay.setGravity(false);
        bossDisplay.setInvulnerable(true);
        bossDisplay.setTransformation(new Transformation(new Vector3f(), new Quaternionf(), new Vector3f(2.5f, 2.5f, 2.5f), new Quaternionf()));
        hitbox.addPassenger((Entity)bossDisplay);
        bossBar = Bukkit.createBossBar((String)("\u00a7f\u00a7l\u0493\u1d00\u0299\u0280\u026a\u1d04\u1d00\u1d1b\u1d0f\u0280 \u029c\u1d07\u1d00\u029f\u1d1b\u029c \u00a78 - \u00a7c" + (int)((double)hp / 15000.0 * 100.0) + "% \u029c\u1d18"), (BarColor)BarColor.RED, (BarStyle)BarStyle.SOLID, (BarFlag[])new BarFlag[0]);
        bossBar.setProgress(1.0);
        Bukkit.getOnlinePlayers().forEach(arg_0 -> ((BossBar)bossBar).addPlayer(arg_0));
    }

    @EventHandler
    public void join(PlayerJoinEvent event) {
        if (bossBar != null) {
            bossBar.addPlayer(event.getPlayer());
        }
    }

    private void damageBoss(Player player, double amount) {
        if ((hp = (int)((double)hp - amount)) < 0) {
            hp = 0;
        }
        bossBar.setTitle("\u00a7f\u00a7l\u0493\u1d00\u0299\u0280\u026a\u1d04\u1d00\u1d1b\u1d0f\u0280 \u029c\u1d07\u1d00\u029f\u1d1b\u029c \u00a78 - \u00a7c" + (int)((double)hp / 15000.0 * 100.0) + "% \u029c\u1d18");
        bossBar.setProgress((double)hp / 15000.0);
        damageMap.put(player.getUniqueId(), damageMap.getOrDefault(player.getUniqueId(), 0.0) + amount);
        if (hp <= 0) {
            this.killBoss();
        }
    }

    private void killBoss() {
        Player winner;
        bossDisplay.remove();
        bossBar.removeAll();
        UUID topDamager = null;
        double highestDamage = 0.0;
        for (Map.Entry<UUID, Double> entry : damageMap.entrySet()) {
            if (!(entry.getValue() > highestDamage)) continue;
            highestDamage = entry.getValue();
            topDamager = entry.getKey();
        }
        if (topDamager != null && (winner = Bukkit.getPlayer(topDamager)) != null) {
            ItemStack reward = CreateItems.createWind();
            winner.getInventory().addItem(new ItemStack[]{reward});
        }
        bossDisplay = null;
        bossBar = null;
        damageMap = null;
    }

    static {
        damageMap = new HashMap<UUID, Double>();
    }
}


package com.keros.ffa.altar.arc1.illusion;

import com.destroystokyo.paper.Title;
import com.keros.ffa.KerosFFA;
import com.keros.ffa.altar.CreateItems;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import me.libraryaddict.disguise.DisguiseAPI;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class killmobandrelog
implements Listener {
    private final KerosFFA plugin;

    public killmobandrelog(KerosFFA plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void some1died(EntityDeathEvent e) {
        Player killer = e.getEntity().getKiller();
        if (killer == null) {
            return;
        }
        ItemStack item = killer.getInventory().getItemInMainHand();
        if (item == null || !item.hasItemMeta()) {
            return;
        }
        ItemMeta meta = item.getItemMeta();
        String name = PlainTextComponentSerializer.plainText().serialize(item.displayName()).trim();
        if (!name.equals(PlainTextComponentSerializer.plainText().serialize(CreateItems.createWandOfIllusion().displayName()).trim())) {
            return;
        }
        EntityType killed = e.getEntity().getType();
        if (Bukkit.getPluginManager().getPlugin("LibsDisguises") == null) {
            killer.sendMessage(String.valueOf(ChatColor.AQUA) + "LibDisguises is not installed, if you'd like to use this item please install it!");
            return;
        }
        ArrayList<String> lore = meta.hasLore() ? new ArrayList<String>(meta.getLore()) : new ArrayList<String>();
        Iterator it = lore.iterator();
        while (it.hasNext()) {
            String line = (String)it.next();
            String stripped = ChatColor.stripColor((String)line);
            if (!stripped.startsWith("Mob saved: ")) continue;
            String previous = stripped.replace("Mob saved: ", "");
            try {
                EntityType prevType = EntityType.valueOf((String)previous.toUpperCase());
                for (Entity entity : killer.getNearbyEntities(10.0, 10.0, 10.0)) {
                    if (!(entity instanceof LivingEntity) || entity.getType() != prevType) continue;
                    entity.remove();
                }
            }
            catch (IllegalArgumentException illegalArgumentException) {
                // empty catch block
            }
            it.remove();
        }
        if (killed.equals(EntityType.PLAYER)) {
            LivingEntity livingEntity = e.getEntity();
            if (livingEntity instanceof Player) {
                Player player = (Player)livingEntity;
                lore.add(((String.valueOf(ChatColor.DARK_RED) + "Mob saved: " + String.valueOf(ChatColor.RED) + player.getName())));
            }
        } else {
            lore.add(((String.valueOf(ChatColor.DARK_RED) + "Mob saved: " + String.valueOf(ChatColor.RED) + killed.name())));
        }
        meta.setLore(lore);
        item.setItemMeta(meta);
        if (killed.equals(EntityType.ENDERMAN) || killed.equals(EntityType.WARDEN) || killed.equals(EntityType.ENDER_DRAGON) || killed.equals(EntityType.ELDER_GUARDIAN)) {
            killer.sendMessage(String.valueOf(ChatColor.GREEN) + String.valueOf(ChatColor.BOLD) + "!! " + String.valueOf(ChatColor.GREEN) + String.valueOf(ChatColor.ITALIC) + "The mob you have captured has special abilities!");
        }
        killer.sendMessage(String.valueOf(ChatColor.DARK_RED) + "You captured a " + String.valueOf(ChatColor.RED) + killed.name());
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        if (event.getPlayer().isOp()) {
            if (!Arrays.stream(event.getPlayer().getInventory().getContents()).toList().contains(CreateItems.createWandOfIllusion())) {
                return;
            }
            if (Bukkit.getPluginManager().getPlugin("LibsDisguises") == null) {
                event.getPlayer().sendMessage(String.valueOf(ChatColor.AQUA) + "LibDisguises is not installed, Illusion wand will work if you install this dependency!");
            }
        }
        if (DisguiseAPI.isDisguised((Entity)event.getPlayer())) {
            DisguiseAPI.undisguiseToAll((Entity)event.getPlayer());
            event.getPlayer().sendTitle(new Title(String.valueOf(ChatColor.GREEN) + "You are now " + String.valueOf(ChatColor.RED) + "VISIBLE" + String.valueOf(ChatColor.GREEN) + "."));
            event.getPlayer().setCooldown(CreateItems.createWandOfIllusion(), 400);
        }
    }

    @EventHandler
    public void onDeath(EntityDeathEvent event) {
        Player player;
        if (Bukkit.getPluginManager().getPlugin("LibsDisguises") == null) {
            return;
        }
        LivingEntity livingEntity = event.getEntity();
        if (livingEntity instanceof Player && DisguiseAPI.isDisguised((Entity)(player = (Player)livingEntity))) {
            DisguiseAPI.undisguiseToAll((Entity)player);
            player.sendTitle(new Title(String.valueOf(ChatColor.GREEN) + "You are now " + String.valueOf(ChatColor.RED) + "VISIBLE" + String.valueOf(ChatColor.GREEN) + "."));
            player.setCooldown(CreateItems.createWandOfIllusion(), 400);
        }
    }
}


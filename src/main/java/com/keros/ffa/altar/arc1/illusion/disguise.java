package com.keros.ffa.altar.arc1.illusion;

import com.destroystokyo.paper.Title;
import com.keros.ffa.altar.CreateItems;
import com.keros.ffa.altar.CooldownManager;
import java.util.List;
import java.util.Optional;
import me.libraryaddict.disguise.DisguiseAPI;
import me.libraryaddict.disguise.disguisetypes.Disguise;
import me.libraryaddict.disguise.disguisetypes.DisguiseType;
import me.libraryaddict.disguise.disguisetypes.MobDisguise;
import me.libraryaddict.disguise.disguisetypes.PlayerDisguise;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Warden;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.plugin.Plugin;

public class disguise
implements Listener {
    private final Plugin plugin;

    public disguise(Plugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onRightClick(PlayerItemConsumeEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();
        if (!item.hasItemMeta()) {
            return;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta.displayName() == null) {
            return;
        }
        String name = PlainTextComponentSerializer.plainText().serialize(item.displayName());
        if (!name.equals(PlainTextComponentSerializer.plainText().serialize(CreateItems.createWandOfIllusion().displayName()))) {
            return;
        }
        if (Bukkit.getPluginManager().getPlugin("LibsDisguises") == null) {
            player.sendMessage(String.valueOf(ChatColor.AQUA) + "LibDisguises is not installed, if you'd like to use this item please install it!");
            event.setCancelled(true);
            return;
        }
        event.setCancelled(true);
        if (player.getCooldown(CreateItems.createWandOfIllusion()) > 0) {
            return;
        }
        List lore = meta.getLore();
        if (lore == null || lore.isEmpty()) {
            return;
        }
        Optional<String> match = lore.stream().filter(l -> ChatColor.stripColor((String)l).contains("Mob saved: ")).findFirst();
        if (match.isEmpty()) {
            return;
        }
        String matchedLine = match.get();
        lore.removeIf(l -> ChatColor.stripColor((String)l).contains("Mob saved:"));
        meta.setLore(lore);
        event.getItem().setItemMeta(meta);
        if (DisguiseAPI.isDisguised((Entity)player)) {
            return;
        }
        player.playSound(player.getLocation(), Sound.ENTITY_ILLUSIONER_MIRROR_MOVE, 1.0f, 1.0f);
        String string = ChatColor.stripColor((String)matchedLine).trim();
        String stored = string.substring("Mob saved: ".length()).trim().toUpperCase();
        Player target = Bukkit.getPlayer((String)stored);
        if (target != null) {
            PlayerDisguise disguise2 = new PlayerDisguise(target.getName());
            DisguiseAPI.disguiseEntity((Entity)player, (Disguise)disguise2);
            CooldownManager.setDuration(player.getUniqueId(), "Illusion Ability", 60L);
        } else {
            try {
                EntityType type = EntityType.valueOf((String)stored);
                DisguiseType disguiseType = DisguiseType.getType((EntityType)type);
                MobDisguise disguise3 = new MobDisguise(disguiseType);
                DisguiseAPI.disguiseEntity((Entity)player, (Disguise)disguise3);
                CooldownManager.setDuration(player.getUniqueId(), "Illusion Ability", 60L);
            }
            catch (IllegalArgumentException illegalArgumentException) {
                // empty catch block
            }
        }
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta)head.getItemMeta();
        meta.setOwningPlayer((OfflinePlayer)event.getPlayer());
        meta.setDisplayName(event.getPlayer().getName() + "'s Head");
        head.setItemMeta((ItemMeta)meta);
        event.getPlayer().getWorld().dropItemNaturally(event.getPlayer().getLocation(), head);
    }

    @EventHandler
    public void craft(CraftItemEvent event) {
        ItemStack crafted = event.getRecipe().getResult();
        Player player = (Player)event.getWhoClicked();
        if (crafted.getType() == Material.STRUCTURE_BLOCK || crafted.getType() == Material.STRIPPED_CRIMSON_HYPHAE) {
            player.sendMessage(String.valueOf(ChatColor.RED) + "You cannot craft this item!");
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void wardenDeath(EntityDeathEvent event) {
        LivingEntity livingEntity = event.getEntity();
        if (livingEntity instanceof Warden) {
            Warden warden = (Warden)livingEntity;
            warden.getWorld().dropItemNaturally(warden.getLocation(), CreateItems.createWardenHeart());
        }
    }

    @EventHandler
    public void onLeftClick(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        Location location = player.getLocation();
        if (Bukkit.getPluginManager().getPlugin("LibsDisguises") == null) {
            player.sendMessage(String.valueOf(ChatColor.AQUA) + "LibDisguises is not installed, if you'd like to use this item please install it!");
            return;
        }
        if (event.getAction() != Action.LEFT_CLICK_AIR && event.getAction() != Action.LEFT_CLICK_BLOCK) {
            return;
        }
        if (!(player.isSneaking() && event.hasItem() && event.getItem().hasItemMeta())) {
            return;
        }
        if (event.getItem() == null) {
            return;
        }
        if (event.getItem().getItemMeta() == null) {
            return;
        }
        String name = PlainTextComponentSerializer.plainText().serialize(event.getItem().displayName());
        if (!name.equals(PlainTextComponentSerializer.plainText().serialize(CreateItems.createWandOfIllusion().displayName()))) {
            return;
        }
        if (!DisguiseAPI.isDisguised((Entity)player)) {
            return;
        }
        player.getWorld().playSound(location, Sound.ENTITY_BLAZE_SHOOT, 1.0f, 1.0f);
        player.getWorld().spawnParticle(Particle.SMOKE, location, 200, 0.5, 1.0, 0.5, 0.1);
        DisguiseAPI.undisguiseToAll((Entity)player);
        player.sendTitle(new Title(String.valueOf(ChatColor.GREEN) + "You are now " + String.valueOf(ChatColor.RED) + "VISIBLE" + String.valueOf(ChatColor.GREEN) + "."));
        player.setCooldown(CreateItems.createWandOfIllusion(), 400);
    }
}


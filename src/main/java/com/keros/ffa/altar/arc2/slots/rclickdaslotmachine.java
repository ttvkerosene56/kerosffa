package com.keros.ffa.altar.arc2.slots;

import com.keros.ffa.KerosFFA;
import com.keros.ffa.altar.CreateItems;
import com.keros.ffa.altar.CooldownManager;
import java.util.List;
import java.util.Random;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

public class rclickdaslotmachine
implements Listener {
    private final KerosFFA plugin;

    public rclickdaslotmachine(KerosFFA plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onRightClick(PlayerInteractEvent e) {
        Player p = e.getPlayer();
        if ((e.getAction() == Action.RIGHT_CLICK_AIR || e.getAction() == Action.RIGHT_CLICK_BLOCK) && e.hasItem() && e.getItem().hasItemMeta()) {
            ItemMeta itemMeta = e.getItem().getItemMeta();
            if (itemMeta.displayName() == null) {
                return;
            }
            String name = PlainTextComponentSerializer.plainText().serialize(e.getItem().displayName()).trim();
            if (name.equals(PlainTextComponentSerializer.plainText().serialize(CreateItems.createCrazySlots().displayName()).trim()) && !CooldownManager.isOnCooldown(p.getUniqueId(), "Crazy Slots")) {
                CooldownManager.setCooldown(p.getUniqueId(), "Crazy Slots", 60L);
                ItemStack Crazyitem = CreateItems.createCrazySlots().clone();
                ItemStack BoneBladeItem = CreateItems.createBoneBlade().clone();
                ItemMeta BoneBladeMeta = BoneBladeItem.getItemMeta();
                List BoneBladeLore = BoneBladeMeta.getLore();
                BoneBladeLore.add(String.valueOf(ChatColor.RED) + String.valueOf(ChatColor.BOLD) + "CRAZY SLOTS");
                BoneBladeMeta.setLore(BoneBladeLore);
                BoneBladeMeta.addEnchant(Enchantment.SHARPNESS, 5, true);
                BoneBladeMeta.addEnchant(Enchantment.FIRE_ASPECT, 2, true);
                BoneBladeMeta.addEnchant(Enchantment.SWEEPING_EDGE, 3, true);
                BoneBladeMeta.addEnchant(Enchantment.LOOTING, 3, true);
                BoneBladeItem.setItemMeta(BoneBladeMeta);
                ItemStack WandItem = CreateItems.createWandOfIllusion();
                ItemMeta WandMeta = WandItem.getItemMeta();
                List WandLore = WandMeta.getLore();
                WandLore.add(String.valueOf(ChatColor.RED) + String.valueOf(ChatColor.BOLD) + "CRAZY SLOTS");
                WandMeta.setLore(WandLore);
                WandMeta.addEnchant(Enchantment.SHARPNESS, 5, true);
                WandMeta.addEnchant(Enchantment.FIRE_ASPECT, 2, true);
                WandMeta.addEnchant(Enchantment.SWEEPING_EDGE, 3, true);
                WandMeta.addEnchant(Enchantment.LOOTING, 3, true);
                WandItem.setItemMeta(WandMeta);
                ItemStack FrostItem = CreateItems.createFrostScythe().clone();
                ItemMeta FrostMeta = FrostItem.getItemMeta();
                List frostLore = FrostMeta.getLore();
                frostLore.add(String.valueOf(ChatColor.RED) + String.valueOf(ChatColor.BOLD) + "CRAZY SLOTS");
                FrostMeta.setLore(frostLore);
                FrostMeta.addEnchant(Enchantment.SHARPNESS, 5, true);
                FrostMeta.addEnchant(Enchantment.FIRE_ASPECT, 2, true);
                FrostMeta.addEnchant(Enchantment.SWEEPING_EDGE, 3, true);
                FrostMeta.addEnchant(Enchantment.LOOTING, 3, true);
                FrostItem.setItemMeta(FrostMeta);
                ItemStack Bloodlust = CreateItems.createBloodlust().clone();
                ItemMeta BloodMeta = Bloodlust.getItemMeta();
                List BloodLore = BloodMeta.getLore();
                BloodLore.add(String.valueOf(ChatColor.RED) + String.valueOf(ChatColor.BOLD) + "CRAZY SLOTS");
                BloodMeta.setLore(BloodLore);
                BloodMeta.addEnchant(Enchantment.SHARPNESS, 5, true);
                BloodMeta.addEnchant(Enchantment.FIRE_ASPECT, 2, true);
                BloodMeta.addEnchant(Enchantment.SWEEPING_EDGE, 3, true);
                BloodMeta.addEnchant(Enchantment.LOOTING, 3, true);
                Bloodlust.setItemMeta(BloodMeta);
                ItemStack VulcanItem = CreateItems.createVulcanCrossbow().clone();
                ItemMeta VulcanMeta = VulcanItem.getItemMeta();
                List VulcanLore = VulcanMeta.getLore();
                VulcanLore.add(String.valueOf(ChatColor.RED) + String.valueOf(ChatColor.BOLD) + "CRAZY SLOTS");
                VulcanMeta.setLore(VulcanLore);
                VulcanMeta.addEnchant(Enchantment.QUICK_CHARGE, 3, true);
                VulcanItem.setItemMeta(VulcanMeta);
                ItemStack HyperionItem = CreateItems.createHype().clone();
                ItemMeta HyperionMeta = HyperionItem.getItemMeta();
                List HyperionLore = HyperionMeta.getLore();
                HyperionLore.add(String.valueOf(ChatColor.RED) + String.valueOf(ChatColor.BOLD) + "CRAZY SLOTS");
                HyperionMeta.setLore(HyperionLore);
                HyperionMeta.addEnchant(Enchantment.SHARPNESS, 5, true);
                HyperionMeta.addEnchant(Enchantment.FIRE_ASPECT, 2, true);
                HyperionMeta.addEnchant(Enchantment.SWEEPING_EDGE, 3, true);
                HyperionMeta.addEnchant(Enchantment.LOOTING, 3, true);
                HyperionItem.setItemMeta(HyperionMeta);
                ItemStack NightPiercerItem = CreateItems.createNightPiercer().clone();
                ItemMeta NightPiercerMeta = NightPiercerItem.getItemMeta();
                List NightLore = NightPiercerMeta.getLore();
                NightLore.add(String.valueOf(ChatColor.RED) + String.valueOf(ChatColor.BOLD) + "CRAZY SLOTS");
                NightPiercerMeta.setLore(NightLore);
                NightPiercerMeta.addEnchant(Enchantment.SHARPNESS, 5, true);
                NightPiercerMeta.addEnchant(Enchantment.FIRE_ASPECT, 2, true);
                NightPiercerMeta.addEnchant(Enchantment.SWEEPING_EDGE, 3, true);
                NightPiercerMeta.addEnchant(Enchantment.LOOTING, 3, true);
                NightPiercerItem.setItemMeta(NightPiercerMeta);
                ItemStack PureBlade2 = CreateItems.createPureBlade().clone();
                ItemMeta puremeta = PureBlade2.getItemMeta();
                List purelore = puremeta.getLore();
                purelore.add(String.valueOf(ChatColor.RED) + String.valueOf(ChatColor.BOLD) + "CRAZY SLOTS");
                puremeta.setLore(purelore);
                puremeta.addEnchant(Enchantment.SHARPNESS, 5, true);
                puremeta.addEnchant(Enchantment.FIRE_ASPECT, 2, true);
                puremeta.addEnchant(Enchantment.SWEEPING_EDGE, 3, true);
                puremeta.addEnchant(Enchantment.LOOTING, 3, true);
                PureBlade2.setItemMeta(puremeta);
                ItemStack Windweaver = CreateItems.createWind().clone();
                ItemMeta windmeta = Windweaver.getItemMeta();
                List windlore = windmeta.getLore();
                purelore.add(String.valueOf(ChatColor.RED) + String.valueOf(ChatColor.BOLD) + "CRAZY SLOTS");
                windmeta.setLore(windlore);
                windmeta.addEnchant(Enchantment.SHARPNESS, 5, true);
                windmeta.addEnchant(Enchantment.FIRE_ASPECT, 2, true);
                windmeta.addEnchant(Enchantment.SWEEPING_EDGE, 3, true);
                windmeta.addEnchant(Enchantment.LOOTING, 3, true);
                Windweaver.setItemMeta(windmeta);
                Random random = new Random();
                int number = random.nextInt(8) + 1;
                PlayerInventory inv = p.getInventory();
                for (int slot = 0; slot < inv.getSize(); ++slot) {
                    Component line;
                    ItemMeta meta;
                    ItemStack stack = inv.getItem(slot);
                    if (stack == null || !stack.hasItemMeta() || !(meta = stack.getItemMeta()).hasLore() || !(line = meta.displayName()).equals(MiniMessage.miniMessage().deserialize("<i:false><color:#D2FF00>Crazy Slots</color>"))) continue;
                    if (number == 1) {
                        p.getInventory().setItem(slot, BoneBladeItem);
                        continue;
                    }
                    if (number == 2) {
                        p.getInventory().setItem(slot, WandItem);
                        continue;
                    }
                    if (number == 3) {
                        p.getInventory().setItem(slot, FrostItem);
                        continue;
                    }
                    if (number == 4) {
                        p.getInventory().setItem(slot, Bloodlust);
                        continue;
                    }
                    if (number == 5) {
                        p.getInventory().setItem(slot, VulcanItem);
                        continue;
                    }
                    if (number == 6) {
                        p.getInventory().setItem(slot, HyperionItem);
                        continue;
                    }
                    if (number == 7) {
                        p.getInventory().setItem(slot, NightPiercerItem);
                        continue;
                    }
                    if (number != 8) continue;
                    p.getInventory().setItem(slot, PureBlade2);
                }
                Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, () -> {
                    for (int slot = 0; slot < inv.getSize(); ++slot) {
                        ItemMeta meta;
                        ItemStack stack = inv.getItem(slot);
                        if (stack == null || !stack.hasItemMeta() || !(meta = stack.getItemMeta()).hasLore()) continue;
                        for (String line : meta.getLore()) {
                            if (!ChatColor.stripColor((String)line).equalsIgnoreCase("crazy slots")) continue;
                            p.getInventory().setItem(slot, Crazyitem);
                        }
                    }
                }, 600L);
            }
        }
    }

    @EventHandler
    public void leave(PlayerQuitEvent e) {
        PlayerInventory inv = e.getPlayer().getInventory();
        for (int slot = 0; slot < inv.getSize(); ++slot) {
            ItemMeta meta;
            ItemStack item = inv.getItem(slot);
            if (item == null || !item.hasItemMeta() || !(meta = item.getItemMeta()).hasLore()) continue;
            for (String line : meta.getLore()) {
                if (!ChatColor.stripColor((String)line).equalsIgnoreCase("crazy slots")) continue;
                inv.setItem(slot, CreateItems.createCrazySlots());
            }
        }
    }

    @EventHandler
    public void drop(PlayerDropItemEvent e) {
        ItemMeta meta;
        ItemStack stack = e.getItemDrop().getItemStack();
        if (stack != null && stack.hasItemMeta() && (meta = stack.getItemMeta()).hasLore()) {
            for (String line : meta.getLore()) {
                if (!ChatColor.stripColor((String)line).equalsIgnoreCase("crazy slots")) continue;
                e.setCancelled(true);
                e.getPlayer().sendMessage(String.valueOf(ChatColor.YELLOW) + "Sorry, but you can't drop this item while its transformed.");
            }
        }
    }

    @EventHandler
    public void death(PlayerDeathEvent e) {
        e.getDrops().replaceAll(item -> {
            if (item == null || !item.hasItemMeta()) {
                return item;
            }
            if (!item.getItemMeta().hasLore()) {
                return item;
            }
            for (String line : item.getItemMeta().getLore()) {
                if (!ChatColor.stripColor((String)line).equalsIgnoreCase("crazy slots")) continue;
                return CreateItems.createCrazySlots();
            }
            return item;
        });
    }
}


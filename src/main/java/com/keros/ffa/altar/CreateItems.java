package com.keros.ffa.altar;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.Consumable;
import io.papermc.paper.datacomponent.item.consumable.ItemUseAnimation;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class CreateItems {
    private CreateItems() {
    }

    private static final Map<String, ItemStack> items = new HashMap<String, ItemStack>();

    public static ItemStack createHype() {
        if (items.containsKey("hype")) {
            return items.get("hype");
        }
        ItemStack itemStack = new ItemStack(Material.NETHERITE_SWORD);
        ItemMeta meta = itemStack.getItemMeta();
        MiniMessage mm = MiniMessage.miniMessage();
        meta.displayName(mm.deserialize("<i:false><b><gradient:#FFFFFF:#D6800E:#FFFFFF>Hyperion</gradient></b>"));
        ArrayList<String> HyperionLore = new ArrayList<String>();
        HyperionLore.add(String.valueOf(ChatColor.GRAY) + "You are immune to fire when holding Hyperion.");
        HyperionLore.add(String.valueOf(ChatColor.GRAY) + "Your abilities inflict " + String.valueOf(ChatColor.WHITE) + "Hallowed Flames" + String.valueOf(ChatColor.GRAY) + " on non-humans.");
        HyperionLore.add("");
        HyperionLore.add(String.valueOf(ChatColor.DARK_GRAY) + "Do not go gentle into that good night.");
        HyperionLore.add(String.valueOf(ChatColor.DARK_GRAY) + "Rage, rage against the dying of the light.");
        HyperionLore.add("");
        HyperionLore.add(String.valueOf(ChatColor.GOLD) + "(OffHand + Crouch) " + String.valueOf(ChatColor.YELLOW) + "Scorching Blade");
        HyperionLore.add(String.valueOf(ChatColor.GRAY) + "Power your next swing with a holy fire, ");
        HyperionLore.add(String.valueOf(ChatColor.GRAY) + "launching a blade of flames towards your enemy.");
        HyperionLore.add(String.valueOf(ChatColor.DARK_GRAY) + "30s Cooldown.");
        HyperionLore.add("");
        HyperionLore.add(String.valueOf(ChatColor.GOLD) + "(Offhand) " + String.valueOf(ChatColor.YELLOW) + "Holy Lance");
        HyperionLore.add(String.valueOf(ChatColor.GRAY) + "Summon a powerful beam of light where you look, ");
        HyperionLore.add(String.valueOf(ChatColor.GRAY) + "dealing a large amount of damage to non-humans.");
        HyperionLore.add(String.valueOf(ChatColor.DARK_GRAY) + "1 minute Cooldown.");
        meta.setLore(HyperionLore);
        meta.setUnbreakable(true);
        meta.setCustomModelData(Integer.valueOf(6));
        itemStack.setItemMeta(meta);
        items.put("hype", itemStack);
        return itemStack;
    }

    public static ItemStack createCopperPick() {
        if (items.containsKey("copperPick")) {
            return items.get("copperPick");
        }
        ItemStack itemStack = new ItemStack(Material.NETHERITE_PICKAXE);
        ItemMeta meta = itemStack.getItemMeta();
        MiniMessage mm = MiniMessage.miniMessage();
        meta.displayName(mm.deserialize("<i:false><b><gradient:#F8CD95:#D6800E>Coppe</gradient><gradient:#D6800E:#D6800E>r Pi</gradient><gradient:#D6800E:#F8CD95>ckaxe</gradient></b>"));
        ArrayList<String> PickLore = new ArrayList<String>();
        PickLore.add(String.valueOf(ChatColor.DARK_GRAY) + String.valueOf(ChatColor.ITALIC) + "A copper pickaxe with special properties...");
        PickLore.add(String.valueOf(ChatColor.GRAY));
        PickLore.add(String.valueOf(ChatColor.YELLOW) + "[Offhand] " + String.valueOf(ChatColor.GRAY) + "To toggle 3x3 mining.");
        PickLore.add("");
        meta.setLore(PickLore);
        meta.setUnbreakable(true);
        meta.setCustomModelData(Integer.valueOf(1));
        itemStack.setItemMeta(meta);
        items.put("copperPick", itemStack);
        return itemStack;
    }

    public static ItemStack createCore() {
        if (items.containsKey("core")) {
            return items.get("core");
        }
        ItemStack item = new ItemStack(Material.CLAY_BALL);
        ItemMeta meta = item.getItemMeta();
        MiniMessage mm = MiniMessage.miniMessage();
        meta.displayName(mm.deserialize("<i:false><color:#9B00DD>Illusion Core</color>"));
        meta.setCustomModelData(Integer.valueOf(1));
        item.setItemMeta(meta);
        items.put("core", item);
        return item;
    }

    public static ItemStack createWardenHead() {
        if (items.containsKey("wardenHead")) {
            return items.get("wardenHead");
        }
        ItemStack WardenHead = new ItemStack(Material.LEATHER_HELMET);
        ItemMeta HeadMeta = WardenHead.getItemMeta();
        MiniMessage mm = MiniMessage.miniMessage();
        HeadMeta.displayName(mm.deserialize("<i:false><color:#338FA0>Warden Head</color>"));
        WardenHead.setItemMeta(HeadMeta);
        items.put("wardenHead", WardenHead);
        return WardenHead;
    }

    public static ItemStack createVulcanHead() {
        if (items.containsKey("vulcanHead")) {
            return items.get("vulcanHead");
        }
        ItemStack VulkanHead = new ItemStack(Material.CLAY_BALL);
        ItemMeta VulkanHeadMeta = VulkanHead.getItemMeta();
        MiniMessage mm = MiniMessage.miniMessage();
        VulkanHeadMeta.displayName(mm.deserialize("<i:false><color:#E55935>Vulcan's Skull</color>"));
        VulkanHeadMeta.setCustomModelData(Integer.valueOf(3));
        VulkanHead.setItemMeta(VulkanHeadMeta);
        items.put("vulcanHead", VulkanHead);
        return VulkanHead;
    }

    public static ItemStack createWardenHeart() {
        if (items.containsKey("wardenHeart")) {
            return items.get("wardenHeart");
        }
        ItemStack item = new ItemStack(Material.CLAY_BALL);
        ItemMeta meta = item.getItemMeta();
        MiniMessage mm = MiniMessage.miniMessage();
        meta.displayName(mm.deserialize("<i:false><color:#338FA0>Warden Heart</color>"));
        meta.setCustomModelData(Integer.valueOf(1));
        item.setItemMeta(meta);
        items.put("wardenHeart", item);
        return item;
    }

    public static ItemStack createWeaponHandle() {
        if (items.containsKey("weaponHandle")) {
            return items.get("weaponHandle");
        }
        ItemStack handle = new ItemStack(Material.CLAY_BALL);
        ItemMeta handleMeta = handle.getItemMeta();
        handleMeta.displayName(MiniMessage.miniMessage().deserialize("<i:false><color:#6B0101>Weapon Handle</color>"));
        handleMeta.setCustomModelData(Integer.valueOf(2));
        handle.setItemMeta(handleMeta);
        items.put("weaponHandle", handle);
        return handle;
    }

    public static ItemStack createFabricator() {
        if (items.containsKey("fabricator")) {
            return items.get("fabricator");
        }
        ItemStack item = new ItemStack(Material.FEATHER);
        ItemMeta meta = item.getItemMeta();
        meta.setCustomModelData(Integer.valueOf(3));
        meta.displayName(MiniMessage.miniMessage().deserialize("<i:false><b><color:#BAE0FF>\u1d21\u026a\u0274\u1d05\u1d21\u1d07\u1d00\u1d20\u1d07\u0280 \u0493\u1d00\u0299\u0280\u026a\u1d04\u1d00\u1d1b\u1d0f\u0280</color></b>"));
        item.setItemMeta(meta);
        items.put("fabricator", item);
        return item;
    }

    public static ItemStack createWandOfIllusion() {
        if (items.containsKey("wandOfIllusion")) {
            return items.get("wandOfIllusion");
        }
        ItemStack itemStack = new ItemStack(Material.NETHERITE_SWORD);
        itemStack.setData(DataComponentTypes.CONSUMABLE, Consumable.consumable().consumeSeconds(1.5f).animation(ItemUseAnimation.BOW).hasConsumeParticles(false).sound(Key.key("")));
        ItemMeta meta = itemStack.getItemMeta();
        MiniMessage mm = MiniMessage.miniMessage();
        meta.displayName(mm.deserialize("<i:false><b><color:#9B00DD>Wand Of Illusion</color></b>"));
        ArrayList<String> WandLore = new ArrayList<String>();
        WandLore.add(String.valueOf(ChatColor.DARK_GRAY) + "When you kill an enemy with the wand,");
        WandLore.add(String.valueOf(ChatColor.DARK_GRAY) + "you capture the mob and gain the ability");
        WandLore.add(String.valueOf(ChatColor.DARK_GRAY) + "to disguise as it, capturing its attributes");
        WandLore.add(String.valueOf(ChatColor.DARK_GRAY) + "and abilities.");
        WandLore.add("");
        WandLore.add(String.valueOf(ChatColor.YELLOW) + "Holding Right-Click");
        WandLore.add(String.valueOf(ChatColor.GRAY) + "Disguises you as the mob/player that is currently");
        WandLore.add(String.valueOf(ChatColor.GRAY) + "stored in the wand.");
        WandLore.add("");
        WandLore.add(String.valueOf(ChatColor.YELLOW) + "Right-Clicking while disguised");
        WandLore.add(String.valueOf(ChatColor.GRAY) + "Uses the mob's ability if applicable.");
        WandLore.add("");
        WandLore.add(String.valueOf(ChatColor.YELLOW) + "Shift-Left-Clicking");
        WandLore.add(String.valueOf(ChatColor.GRAY) + "Removes your disguise, returning you back to normal.");
        WandLore.add("");
        WandLore.add(String.valueOf(ChatColor.RED) + "On Mob Kill");
        WandLore.add(String.valueOf(ChatColor.GRAY) + "Stores the mob's attributes and abilities in the wand.");
        WandLore.add("");
        WandLore.add(String.valueOf(ChatColor.RED) + "On Player Kill");
        WandLore.add(String.valueOf(ChatColor.GRAY) + "Stores the name and skin of the player");
        WandLore.add(String.valueOf(ChatColor.GRAY) + "in the wand, making you look identical");
        WandLore.add(String.valueOf(ChatColor.GRAY) + "to the player you killed when disguising.");
        meta.setLore(WandLore);
        meta.setUnbreakable(true);
        meta.setCustomModelData(Integer.valueOf(2));
        itemStack.setItemMeta(meta);
        items.put("wandOfIllusion", itemStack);
        return itemStack;
    }

    public static ItemStack createVulcanCrossbow() {
        if (items.containsKey("vulcanCrossbow")) {
            return items.get("vulcanCrossbow");
        }
        ItemStack item = new ItemStack(Material.CROSSBOW);
        ItemMeta meta = item.getItemMeta();
        MiniMessage mm = MiniMessage.miniMessage();
        meta.displayName(mm.deserialize("<i:false><b><gradient:#E55935:#E55935>Vulcan's Crossbow</gradient></b>"));
        ArrayList<String> VulcanLore = new ArrayList<String>();
        VulcanLore.add(String.valueOf(ChatColor.DARK_GRAY) + "The Legendary crossbow of Vulcan.");
        VulcanLore.add(String.valueOf(ChatColor.DARK_GRAY) + "All arrows inserted in it seem to gain");
        VulcanLore.add(String.valueOf(ChatColor.DARK_GRAY) + "Flaming properties.");
        VulcanLore.add("");
        String var10001 = String.valueOf(ChatColor.YELLOW);
        VulcanLore.add(var10001 + "Vulcan's Wrath " + String.valueOf(ChatColor.GOLD) + "(Crouch-RMB)");
        VulcanLore.add(String.valueOf(ChatColor.GRAY) + "Your next shot becomes an explosive fireball, ");
        VulcanLore.add(String.valueOf(ChatColor.GRAY) + "destroying anything it touches.");
        VulcanLore.add(String.valueOf(ChatColor.DARK_GRAY) + "45s cooldown.");
        VulcanLore.add("");
        var10001 = String.valueOf(ChatColor.YELLOW);
        VulcanLore.add(var10001 + "Scattershot " + String.valueOf(ChatColor.GOLD) + "(Passive)");
        VulcanLore.add(String.valueOf(ChatColor.GRAY) + "The crossbow shoots three tightly-packed arrows, with ");
        VulcanLore.add(String.valueOf(ChatColor.GRAY) + "each arrow having shield-piercing properties.");
        VulcanLore.add(String.valueOf(ChatColor.GRAY) + "The middle arrow ignites the enemy on fire.");
        meta.setLore(VulcanLore);
        meta.setUnbreakable(true);
        meta.setCustomModelData(Integer.valueOf(1));
        item.setItemMeta(meta);
        items.put("vulcanCrossbow", item);
        return item;
    }

    public static ItemStack createCopperHelmet() {
        ItemStack copperhelm = new ItemStack(Material.NETHERITE_HELMET);
        ItemMeta meta = copperhelm.getItemMeta();
        MiniMessage mm = MiniMessage.miniMessage();
        meta.setItemModel(NamespacedKey.minecraft("custom/copper_helmet"));
        copperhelm.setItemMeta(meta);
        return copperhelm;
    }

    public static ItemStack createNightPiercer() {
        if (items.containsKey("nightPiercer")) {
            return items.get("nightPiercer");
        }
        ItemStack nightpiercer = new ItemStack(Material.NETHERITE_SWORD);
        ItemMeta meta = nightpiercer.getItemMeta();
        MiniMessage mm = MiniMessage.miniMessage();
        meta.displayName(mm.deserialize("<i:false><b><gradient:#830000:#D90303>Night</gradient><gradient:#D90303:#540000>piercer</gradient></b>"));
        ArrayList<String> lore = new ArrayList<String>();
        lore.add(String.valueOf(ChatColor.GRAY) + "You gain " + String.valueOf(ChatColor.WHITE) + "Regeneration I" + String.valueOf(ChatColor.GRAY) + " during nighttime while ");
        lore.add(String.valueOf(ChatColor.GRAY) + "holding Nightpiercer.");
        lore.add("");
        lore.add(String.valueOf(ChatColor.DARK_GRAY) + String.valueOf(ChatColor.ITALIC) + "Vampiri sunt praedatores noctis ultimi.");
        lore.add("");
        lore.add(String.valueOf(ChatColor.GOLD) + "(Offhand + Crouch)" + String.valueOf(ChatColor.YELLOW) + " Transformation");
        lore.add(String.valueOf(ChatColor.GRAY) + "Temporarily turn into a cloud of bats ");
        lore.add(String.valueOf(ChatColor.GRAY) + "that flies in the direction you look.");
        lore.add(String.valueOf(ChatColor.DARK_GRAY) + "30 second Cooldown.");
        lore.add("");
        lore.add(String.valueOf(ChatColor.GOLD) + "(Offhand) " + String.valueOf(ChatColor.YELLOW) + "Crimson Bite");
        lore.add(String.valueOf(ChatColor.GRAY) + "Slash your sword in the form of a bite.");
        lore.add(String.valueOf(ChatColor.GRAY) + "Non-vampires hit will temporarily loose 1 heart ");
        lore.add(String.valueOf(ChatColor.GRAY) + "and you will gain 2 hearts (Lasts 10 seconds)");
        lore.add(String.valueOf(ChatColor.DARK_GRAY) + "1 minute Cooldown.");
        meta.setLore(lore);
        meta.setUnbreakable(true);
        meta.setCustomModelData(Integer.valueOf(5));
        nightpiercer.setItemMeta(meta);
        items.put("nightPiercer", nightpiercer);
        return nightpiercer;
    }

    public static ItemStack createNightPiercerShard() {
        if (items.containsKey("nightPiercerShard")) {
            return items.get("nightPiercerShard");
        }
        ItemStack shard = new ItemStack(Material.AMETHYST_SHARD);
        ItemMeta meta = shard.getItemMeta();
        MiniMessage mm = MiniMessage.miniMessage();
        meta.displayName(mm.deserialize("<i:false><b><gradient:#830000:#D90303:#540000>Vampire Shard</gradient></b>"));
        meta.setCustomModelData(Integer.valueOf(1));
        shard.setItemMeta(meta);
        items.put("nightPiercerShard", shard);
        return shard;
    }

    public static ItemStack createHypeShard() {
        if (items.containsKey("hypeShard")) {
            return items.get("hypeShard");
        }
        ItemStack shard = new ItemStack(Material.AMETHYST_SHARD);
        ItemMeta meta = shard.getItemMeta();
        MiniMessage mm = MiniMessage.miniMessage();
        meta.displayName(mm.deserialize("<i:false><b><gradient:#FFFFFF:#D6800E>Hyperi</gradient><gradient:#D6800E:#FFFFFF>on Shard</gradient></b>"));
        meta.setCustomModelData(Integer.valueOf(2));
        shard.setItemMeta(meta);
        items.put("hypeShard", shard);
        return shard;
    }

    public static ItemStack createBloodlust() {
        if (items.containsKey("bloodlust")) {
            return items.get("bloodlust");
        }
        ItemStack Bloodlust = new ItemStack(Material.NETHERITE_SWORD);
        ItemMeta BloodMeta = Bloodlust.getItemMeta();
        BloodMeta.displayName(MiniMessage.miniMessage().deserialize("<i:false><b><gradient:#940202:#D90303>Bloo</gradient><gradient:#D90303:#AC0000>dlust</gradient></b>"));
        ArrayList<String> BloodLore = new ArrayList<String>();
        BloodLore.add(String.valueOf(ChatColor.DARK_GRAY) + "The more you kill with it, the stronger you");
        BloodLore.add(String.valueOf(ChatColor.DARK_GRAY) + "become.");
        BloodLore.add("");
        BloodLore.add(String.valueOf(ChatColor.DARK_AQUA) + String.valueOf(ChatColor.BOLD) + "!! " + String.valueOf(ChatColor.AQUA) + "Shift-Left-Click to view kill count.");
        BloodLore.add("");
        String var10001 = String.valueOf(ChatColor.YELLOW);
        BloodLore.add(var10001 + "Infection" + String.valueOf(ChatColor.GOLD) + " (0+ Kills)");
        BloodLore.add(String.valueOf(ChatColor.GRAY) + "15% chance to bleed an enemy on hit.");
        BloodLore.add(String.valueOf(ChatColor.DARK_GRAY) + "15 second cooldown.");
        BloodLore.add("");
        var10001 = String.valueOf(ChatColor.YELLOW);
        BloodLore.add(var10001 + "Speed II" + String.valueOf(ChatColor.GOLD) + " (1+ Kill)");
        var10001 = String.valueOf(ChatColor.GRAY);
        BloodLore.add(var10001 + "Gain permanent" + String.valueOf(ChatColor.WHITE) + " Speed II " + String.valueOf(ChatColor.GRAY) + "when ");
        BloodLore.add(String.valueOf(ChatColor.GRAY) + "holding Bloodlust.");
        BloodLore.add("");
        var10001 = String.valueOf(ChatColor.YELLOW);
        BloodLore.add(var10001 + "Blood Tracker" + String.valueOf(ChatColor.GOLD) + " (2+ Kills)");
        BloodLore.add(String.valueOf(ChatColor.GRAY) + "Track the blood of nearby players ");
        BloodLore.add(String.valueOf(ChatColor.GRAY) + "when holding Bloodlust.");
        BloodLore.add(String.valueOf(ChatColor.GRAY) + "Only you can see the particles.");
        BloodLore.add("");
        var10001 = String.valueOf(ChatColor.YELLOW);
        BloodLore.add(var10001 + "Blood Trail" + String.valueOf(ChatColor.GOLD) + " (3+ Kills) ");
        BloodLore.add(String.valueOf(ChatColor.GRAY) + "Submerge yourself in a puddle of blood.");
        BloodLore.add(String.valueOf(ChatColor.DARK_GRAY) + "1 minute cooldown.");
        BloodLore.add("");
        var10001 = String.valueOf(ChatColor.YELLOW);
        BloodLore.add(var10001 + "Strength I" + String.valueOf(ChatColor.GOLD) + " (4+ Kills)");
        var10001 = String.valueOf(ChatColor.GRAY);
        BloodLore.add(var10001 + "Gain permanent" + String.valueOf(ChatColor.WHITE) + " Strength I " + String.valueOf(ChatColor.GRAY) + "when ");
        BloodLore.add(String.valueOf(ChatColor.GRAY) + "holding Bloodlust.");
        BloodLore.add("");
        var10001 = String.valueOf(ChatColor.YELLOW);
        BloodLore.add(var10001 + "Blood Hook" + String.valueOf(ChatColor.GOLD) + " (5+ Kills) ");
        BloodLore.add(String.valueOf(ChatColor.GRAY) + "Throw a blood chain in front of you, ");
        BloodLore.add(String.valueOf(ChatColor.GRAY) + "pulling anything it touches towards you.");
        BloodLore.add(String.valueOf(ChatColor.DARK_GRAY) + "30 second cooldown.");
        BloodMeta.setLore(BloodLore);
        BloodMeta.setUnbreakable(true);
        BloodMeta.setCustomModelData(Integer.valueOf(3));
        Bloodlust.setItemMeta(BloodMeta);
        items.put("bloodlust", Bloodlust);
        return Bloodlust;
    }

    public static ItemStack createCrazySlots() {
        if (items.containsKey("crazySlots")) {
            return items.get("crazySlots");
        }
        ItemStack crazyslots = new ItemStack(Material.CLAY_BALL);
        ItemMeta meta = crazyslots.getItemMeta();
        MiniMessage mm = MiniMessage.miniMessage();
        meta.displayName(mm.deserialize("<i:false><color:#D2FF00>Crazy Slots</color>"));
        ArrayList<String> lore = new ArrayList<String>();
        lore.add(String.valueOf(ChatColor.WHITE) + "Right-Click to transform into a random legendary weapon!");
        lore.add(String.valueOf(ChatColor.DARK_GRAY) + "Transforms for 30 seconds");
        lore.add(String.valueOf(ChatColor.DARK_GRAY) + "Cooldown: 60 seconds");
        meta.setLore(lore);
        meta.setUnbreakable(true);
        meta.setCustomModelData(Integer.valueOf(4));
        crazyslots.setItemMeta(meta);
        items.put("crazySlots", crazyslots);
        return crazyslots;
    }

    public static ItemStack createFrostScythe() {
        if (items.containsKey("frostScythe")) {
            return items.get("frostScythe");
        }
        ItemStack frostscythe = new ItemStack(Material.NETHERITE_SWORD);
        frostscythe.setData(DataComponentTypes.CONSUMABLE, Consumable.consumable().consumeSeconds(2.0f).animation(ItemUseAnimation.BOW).hasConsumeParticles(false).sound(Key.key("")));
        ItemMeta meta = frostscythe.getItemMeta();
        MiniMessage mm = MiniMessage.miniMessage();
        meta.displayName(mm.deserialize("<i:false><b><color:#3BC6FD>Frost Scythe</color></b>"));
        ArrayList<String> lore = new ArrayList<String>();
        lore.add(String.valueOf(ChatColor.DARK_GRAY) + "An ancient scythe used to harvest ");
        lore.add(String.valueOf(ChatColor.DARK_GRAY) + "seas of ice. The scythe is cool to ");
        lore.add(String.valueOf(ChatColor.DARK_GRAY) + "the touch.");
        lore.add("");
        lore.add(String.valueOf(ChatColor.YELLOW) + "Command of Ice " + String.valueOf(ChatColor.GOLD) + "(Crouch-RMB)");
        lore.add(String.valueOf(ChatColor.GRAY) + "Summon three blocks of ice above your ");
        lore.add(String.valueOf(ChatColor.GRAY) + "head, followed by throwing themselves ");
        lore.add(String.valueOf(ChatColor.GRAY) + "in any direction you look.");
        lore.add(String.valueOf(ChatColor.DARK_GRAY) + "45s Cooldown.");
        lore.add("");
        lore.add(String.valueOf(ChatColor.YELLOW) + "Scythe Throw " + String.valueOf(ChatColor.GOLD) + "(Hold-RMB)");
        lore.add(String.valueOf(ChatColor.GRAY) + "Throw your Frost Scythe in the ");
        lore.add(String.valueOf(ChatColor.GRAY) + "direction you're looking, slowing ");
        lore.add(String.valueOf(ChatColor.GRAY) + "down anything hit by it");
        meta.setLore(lore);
        meta.setUnbreakable(true);
        meta.setCustomModelData(Integer.valueOf(4));
        frostscythe.setItemMeta(meta);
        items.put("frostScythe", frostscythe);
        return frostscythe;
    }

    public static ItemStack createPureBlade() {
        if (items.containsKey("pureBlade")) {
            return items.get("pureBlade");
        }
        ItemStack item = new ItemStack(Material.NETHERITE_SWORD);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(String.valueOf(ChatColor.WHITE) + String.valueOf(ChatColor.BOLD) + "Pure Blade");
        ArrayList<String> lore = new ArrayList<String>();
        lore.add(String.valueOf(ChatColor.DARK_GRAY) + "Crafted in the outskirts of the City of Tears, ");
        lore.add(String.valueOf(ChatColor.DARK_GRAY) + "this weapon grants the wielder the power of the void ");
        lore.add(String.valueOf(ChatColor.DARK_GRAY) + "and unmatched swordsmanship");
        lore.add("");
        lore.add(String.valueOf(ChatColor.WHITE) + String.valueOf(ChatColor.BOLD) + "s\u029c\u1d00\u1d05\u1d07 s\u1d0f\u1d1c\u029f");
        lore.add(String.valueOf(ChatColor.GRAY) + "[Offhand]");
        lore.add("");
        lore.add(String.valueOf(ChatColor.GRAY) + "Conjure a shadow that will fly forward and destroy foes");
        lore.add(String.valueOf(ChatColor.GRAY) + "in its path. Pierces through enemies and walls.");
        lore.add(String.valueOf(ChatColor.GRAY) + "Enemies hit will recieve " + String.valueOf(ChatColor.WHITE) + "Glowing & Slowness II" + String.valueOf(ChatColor.GRAY) + " for " + String.valueOf(ChatColor.WHITE) + "5s");
        lore.add(String.valueOf(ChatColor.DARK_GRAY) + "45s cooldown.");
        lore.add("");
        lore.add(String.valueOf(ChatColor.WHITE) + String.valueOf(ChatColor.BOLD) + "\u1d04\u028f\u1d04\u029f\u1d0f\u0274\u1d07 s\u029f\u1d00s\u029c");
        lore.add(String.valueOf(ChatColor.GRAY) + "[Offhand + Crouch]");
        lore.add("");
        lore.add(String.valueOf(ChatColor.GRAY) + "Unleash a spinning attack that damages enemies");
        lore.add(String.valueOf(ChatColor.GRAY) + "from all sides, cutting webs & granting you ");
        lore.add(String.valueOf(ChatColor.WHITE) + "immense speed " + String.valueOf(ChatColor.GRAY) + "for a " + String.valueOf(ChatColor.WHITE) + "brief moment.");
        lore.add(String.valueOf(ChatColor.DARK_GRAY) + "30s cooldown.");
        meta.setLore(lore);
        meta.setUnbreakable(true);
        meta.setCustomModelData(Integer.valueOf(7));
        item.setItemMeta(meta);
        items.put("pureBlade", item);
        return item;
    }

    public static ItemStack createWind() {
        if (items.containsKey("wind")) {
            return items.get("wind");
        }
        ItemStack windweaver = new ItemStack(Material.NETHERITE_SWORD);
        ItemMeta meta = windweaver.getItemMeta();
        MiniMessage mm = MiniMessage.miniMessage();
        meta.displayName(mm.deserialize("<i:false><b><gradient:#56AAAE:#FFFFFF:#56AAAE>\u1d21\u026a\u0274\u1d05\u1d21\u1d07\u1d00\u1d20\u1d07\u0280</gradient></b>"));
        ArrayList<String> lore = new ArrayList<String>();
        lore.add("");
        lore.add(String.valueOf(ChatColor.WHITE) + "[Offhand] " + String.valueOf(ChatColor.LIGHT_PURPLE) + String.valueOf(ChatColor.BOLD) + "\u1d21\u026a\u0274\u1d05 \u029f\u1d07\u1d00\u1d18" + String.valueOf(ChatColor.DARK_GRAY) + " - " + String.valueOf(ChatColor.YELLOW) + "\u231a15.0s");
        lore.add(String.valueOf(ChatColor.DARK_PURPLE) + "Leap in the direction you're looking.");
        lore.add(String.valueOf(ChatColor.DARK_PURPLE) + "Briefly gain " + String.valueOf(ChatColor.WHITE) + "Speed IV");
        lore.add("");
        lore.add(String.valueOf(ChatColor.WHITE) + "[Sneak + Offhand] " + String.valueOf(ChatColor.LIGHT_PURPLE) + String.valueOf(ChatColor.BOLD) + "\u1d21\u026a\u0274\u1d05\u1d21\u1d07\u1d00\u1d20\u1d07\u0280 \u0262\u1d1cs\u1d1b " + String.valueOf(ChatColor.DARK_GRAY) + "- " + String.valueOf(ChatColor.YELLOW) + "\u231a15-30.0s");
        lore.add(String.valueOf(ChatColor.DARK_PURPLE) + "Hold crouch to charge a powerful ");
        lore.add(String.valueOf(ChatColor.DARK_PURPLE) + "knockback burst. The longer you stay crouched the more powerful it gets.");
        meta.setLore(lore);
        meta.setUnbreakable(true);
        meta.setCustomModelData(Integer.valueOf(12));
        windweaver.setItemMeta(meta);
        items.put("wind", windweaver);
        return windweaver;
    }

    public static ItemStack createBoneBlade() {
        if (items.containsKey("boneBlade")) {
            return items.get("boneBlade");
        }
        ItemStack boneblade = new ItemStack(Material.NETHERITE_SWORD);
        ItemMeta meta = boneblade.getItemMeta();
        MiniMessage mm = MiniMessage.miniMessage();
        meta.displayName(mm.deserialize("<i:false><b><gradient:#B5BCAB:#BDF6BB:#ADB3A5>Bone Blade</gradient></b>"));
        ArrayList<String> lore = new ArrayList<String>();
        lore.add(String.valueOf(ChatColor.DARK_GRAY) + "A blade made from the oldest ");
        lore.add(String.valueOf(ChatColor.DARK_GRAY) + "bones known to mankind.");
        lore.add(String.valueOf(ChatColor.DARK_GRAY) + "Some say the bones are still alive.");
        lore.add("");
        lore.add(String.valueOf(ChatColor.YELLOW) + "Skeletal Leap " + String.valueOf(ChatColor.GOLD) + "(RMB)");
        lore.add(String.valueOf(ChatColor.GRAY) + "Leap in the direction you're looking, ");
        lore.add(String.valueOf(ChatColor.GRAY) + "gaining " + String.valueOf(ChatColor.WHITE) + "Speed III " + String.valueOf(ChatColor.GRAY) + "for a few seconds.");
        lore.add(String.valueOf(ChatColor.DARK_GRAY) + "30s cooldown.");
        lore.add("");
        lore.add(String.valueOf(ChatColor.YELLOW) + "Bone Cage " + String.valueOf(ChatColor.GOLD) + "(Crouch-RMB)");
        lore.add(String.valueOf(ChatColor.GRAY) + "Throw a fast-moving projectile in front of ");
        lore.add(String.valueOf(ChatColor.GRAY) + "you that stuns any player that gets hit for ");
        lore.add(String.valueOf(ChatColor.GRAY) + "a few seconds.");
        lore.add(String.valueOf(ChatColor.DARK_GRAY) + "60s cooldown.");
        meta.setLore(lore);
        meta.setUnbreakable(true);
        meta.setCustomModelData(Integer.valueOf(1));
        boneblade.setItemMeta(meta);
        items.put("boneBlade", boneblade);
        return boneblade;
    }
}


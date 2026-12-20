package com.keros.ffa.altar.arc1.blood;

import com.keros.ffa.altar.CreateItems;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class effects {
    private final Plugin plugin;

    public effects(Plugin plugin) {
        this.plugin = plugin;
    }

    public void start() {
        int BloodlustLevel = this.plugin.getConfig().getInt("blood-lust-level");
        Bukkit.getScheduler().scheduleSyncRepeatingTask(this.plugin, () -> Bukkit.getOnlinePlayers().forEach(player -> {
            ItemStack item = player.getInventory().getItemInMainHand();
            String name = PlainTextComponentSerializer.plainText().serialize(item.displayName()).trim();
            if (!name.equals(PlainTextComponentSerializer.plainText().serialize(CreateItems.createBloodlust().displayName()).trim())) {
                return;
            }
            if (BloodlustLevel >= 1) {
                player.removePotionEffect(PotionEffectType.SPEED);
                player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 40, 1, false, false, true));
                if (BloodlustLevel >= 4) {
                    player.removePotionEffect(PotionEffectType.STRENGTH);
                    player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 40, 0, false, false, true));
                }
            }
        }), 10L, 10L);
    }
}


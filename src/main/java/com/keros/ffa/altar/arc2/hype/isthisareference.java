package com.keros.ffa.altar.arc2.hype;

import com.keros.ffa.altar.CreateItems;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

public class isthisareference
implements Listener {
    @EventHandler
    public void onAttack2(EntityDamageByEntityEvent e) {
        Entity damager = e.getDamager();
        if (damager instanceof Player) {
            ItemStack item;
            Player attacker = (Player)damager;
            if (e.getEntity() instanceof LivingEntity && (item = attacker.getInventory().getItemInMainHand()) != null && item.hasItemMeta() && item.getItemMeta().hasDisplayName()) {
                String name = PlainTextComponentSerializer.plainText().serialize(item.displayName());
                if (!name.equals(PlainTextComponentSerializer.plainText().serialize(CreateItems.createHype().displayName()))) {
                    return;
                }
                this.spawnSlash(attacker);
            }
        }
    }

    private void spawnSlash(Player player) {
        Location start = player.getEyeLocation();
        Vector direction = start.getDirection().normalize();
        for (double i = -0.6; i <= 0.6; i += 0.15) {
            Vector offset = direction.clone().rotateAroundY(i).rotateAroundX(i).multiply(4);
            Location particleLoc = start.clone().add(offset);
            player.getWorld().spawnParticle(Particle.FLAME, particleLoc, 1, 0.1, 0.1, 0.1, 0.001);
        }
    }
}


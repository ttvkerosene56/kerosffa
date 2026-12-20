package com.keros.ffa.altar.arc2.hype;

import com.keros.ffa.KerosFFA;
import com.keros.ffa.altar.CreateItems;
import com.keros.ffa.altar.CooldownManager;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;

public class fuckyou
implements Listener {
    private final KerosFFA plugin;

    public fuckyou(KerosFFA plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onRightClick(PlayerSwapHandItemsEvent e) {
        Player p = e.getPlayer();
        if (!e.getOffHandItem().equals(ItemStack.of((Material)Material.AIR))) {
            if (!e.getOffHandItem().hasItemMeta()) {
                return;
            }
            if (e.getOffHandItem().getItemMeta().displayName() == null) {
                return;
            }
            String name = PlainTextComponentSerializer.plainText().serialize(e.getOffHandItem().displayName()).trim();
            if (!name.equals(PlainTextComponentSerializer.plainText().serialize(CreateItems.createHype().displayName()).trim())) {
                return;
            }
            if (p.isSneaking() && !CooldownManager.isOnCooldown(p.getUniqueId(), "Scorching Blade")) {
                CooldownManager.setCooldown(p.getUniqueId(), "Scorching Blade", 30L);
                p.addScoreboardTag("Scorching");
                e.setCancelled(true);
            }
        }
    }
}


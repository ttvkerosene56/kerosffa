package com.keros.ffa.altar.arc3.copperpick;

import com.keros.ffa.altar.CreateItems;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;

public class CopperPickaxe
implements Listener {
    public boolean meo;

    @EventHandler
    public void BlockBreakEvent(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if (player.getInventory().getItemInMainHand().getItemMeta() == null) {
            return;
        }
        if (player.getInventory().getItemInMainHand().getItemMeta().displayName() == null) {
            return;
        }
        String name = PlainTextComponentSerializer.plainText().serialize(player.getInventory().getItemInMainHand().displayName()).trim();
        if (!name.equals(PlainTextComponentSerializer.plainText().serialize(CreateItems.createCopperPick().displayName()).trim())) {
            return;
        }
        if (this.meo) {
            for (int x = -1; x <= 1; ++x) {
                for (int y = -1; y <= 1; ++y) {
                    for (int z = -1; z <= 1; ++z) {
                        Block loopBlock = event.getBlock().getLocation().clone().add((double)x, (double)y, (double)z).getBlock();
                        if (loopBlock.getType().getHardness() == -1.0f) continue;
                        loopBlock.breakNaturally(player.getInventory().getItemInMainHand());
                    }
                }
            }
        }
    }

    @EventHandler
    public void PlayerSwapHandEvent(PlayerSwapHandItemsEvent offhand) {
        Player p = offhand.getPlayer();
        ItemStack item = p.getInventory().getItemInMainHand();
        if (item.getItemMeta() == null) {
            return;
        }
        if (item.getItemMeta().displayName() == null) {
            return;
        }
        String name = PlainTextComponentSerializer.plainText().serialize(item.displayName()).trim();
        if (!name.equals(PlainTextComponentSerializer.plainText().serialize(CreateItems.createCopperPick().displayName()).trim())) {
            return;
        }
        offhand.setCancelled(true);
        if (this.meo) {
            this.meo = false;
            p.sendActionBar(Component.text((String)"3x3 Mining: ", (TextColor)NamedTextColor.GOLD).append((Component)Component.text((String)"Disabled", (TextColor)NamedTextColor.RED)));
        } else {
            this.meo = true;
            p.sendActionBar(Component.text((String)"3x3 Mining: ", (TextColor)NamedTextColor.GOLD).append((Component)Component.text((String)"Enabled", (TextColor)NamedTextColor.GREEN)));
        }
    }
}


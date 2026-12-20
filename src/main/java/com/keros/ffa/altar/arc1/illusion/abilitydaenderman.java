package com.keros.ffa.altar.arc1.illusion;

import com.keros.ffa.altar.CreateItems;
import com.keros.ffa.altar.CooldownManager;
import java.util.HashMap;
import java.util.UUID;
import me.libraryaddict.disguise.DisguiseAPI;
import me.libraryaddict.disguise.disguisetypes.DisguiseType;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Particle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class abilitydaenderman
implements Listener {
    private final HashMap<UUID, Long> cooldown = new HashMap();
    private final HashMap<UUID, BossBar> cooldownBars = new HashMap();
    private final JavaPlugin plugin;

    public abilitydaenderman(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onRightClick(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (event.getAction() != Action.RIGHT_CLICK_AIR || event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        if (player.isSneaking()) {
            return;
        }
        if (!event.hasItem() || !event.getItem().hasItemMeta()) {
            return;
        }
        if (DisguiseAPI.getDisguise((Entity)player) == null) {
            return;
        }
        String name = PlainTextComponentSerializer.plainText().serialize(event.getItem().displayName()).trim();
        if (!name.equals(PlainTextComponentSerializer.plainText().serialize(CreateItems.createWandOfIllusion().displayName()).trim())) {
            return;
        }
        if (DisguiseAPI.getDisguise((Entity)player).getType().equals(DisguiseType.ENDERMAN)) {
            return;
        }
        if (CooldownManager.isOnCooldown(player.getUniqueId(), "Enderman Teleport")) {
            return;
        }
        CooldownManager.setCooldown(player.getUniqueId(), "Enderman Teleport", 20L);
        player.getWorld().spawnParticle(Particle.END_ROD, player.getLocation(), 20, 0.5, 0.5, 0.5);
        EnderPearl pearl = (EnderPearl)player.launchProjectile(EnderPearl.class);
        pearl.setVelocity(player.getLocation().getDirection().multiply(1.5));
    }
}


package com.keros.ffa.altar.arc1.Bone;

import com.keros.ffa.KerosFFA;
import com.keros.ffa.altar.CreateItems;
import com.keros.ffa.altar.CooldownManager;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

public class SkeletalDash
implements Listener {
    private final KerosFFA plugin;

    public SkeletalDash(KerosFFA plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onRightClick(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        if (player.isSneaking()) {
            return;
        }
        if (!event.hasItem() || !event.getItem().hasItemMeta()) {
            return;
        }
        ItemMeta meta = event.getItem().getItemMeta();
        if (meta.displayName() == null) {
            return;
        }
        String name = PlainTextComponentSerializer.plainText().serialize(event.getItem().displayName()).trim();
        if (!name.equals(PlainTextComponentSerializer.plainText().serialize(CreateItems.createBoneBlade().displayName()).trim())) {
            return;
        }
        if (CooldownManager.isOnCooldown(player.getUniqueId(), "Skeletal Leap")) {
            return;
        }
        CooldownManager.setCooldown(player.getUniqueId(), "Skeletal Leap", 30L);
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 80, 2, true, false));
        Vector direction = player.getLocation().getDirection().normalize();
        Vector velocity = direction.multiply(2);
        player.setVelocity(velocity);
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_SKELETON_DEATH, 1.0f, 1.7f);
    }
}


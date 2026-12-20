package com.keros.ffa.altar.arc1.Bone;

import com.keros.ffa.KerosFFA;
import com.keros.ffa.altar.CreateItems;
import com.keros.ffa.altar.CooldownManager;
import java.util.ArrayList;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

public class BoneStun
implements Listener {
    private final KerosFFA plugin;

    public BoneStun(KerosFFA plugin) {
        this.plugin = plugin;
    }

    private void cirlce(final Player player, final int durationTicks) {
        final ArrayList<ArmorStand> stands = new ArrayList<ArmorStand>();
        Location center = player.getLocation().add(0.0, 0.5, 0.0);
        for (int i = 0; i < 3; ++i) {
            double angle = 2.0943951023931953 * (double)i;
            double x = 1.5 * Math.cos(angle);
            double z = 1.5 * Math.sin(angle);
            Location loc = center.clone().add(x, 0.0, z);
            ArmorStand stand = (ArmorStand)player.getWorld().spawnEntity(loc, EntityType.ARMOR_STAND);
            stand.setInvisible(true);
            stand.setMarker(true);
            stand.setGravity(false);
            stand.setSmall(true);
            stand.getEquipment().setHelmet(new ItemStack(Material.BONE_BLOCK));
            stands.add(stand);
        }
        new BukkitRunnable(){
            double angle = 0.0;
            int ticks = 0;

            public void run() {
                if (this.ticks++ > durationTicks || !player.isOnline()) {
                    stands.forEach(Entity::remove);
                    this.cancel();
                    return;
                }
                Location center = player.getLocation().add(0.0, 0.5, 0.0);
                double step = Math.PI * 2 / (double)stands.size();
                for (int i = 0; i < stands.size(); ++i) {
                    ArmorStand stand = (ArmorStand)stands.get(i);
                    double a = this.angle + (double)i * step;
                    double x = 1.5 * Math.cos(a);
                    double z = 1.5 * Math.sin(a);
                    Location loc = center.clone().add(x, 0.0, z);
                    stand.teleport(loc);
                    stand.setRotation((float)Math.toDegrees(-a), 0.0f);
                }
                this.angle += 0.25;
            }
        }.runTaskTimer((Plugin)this.plugin, 0L, 1L);
    }

    public void stunPlayer(Player player, int durationTicks) {
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_SKELETON_DEATH, 1.0f, 1.0f);
        this.cirlce(player, durationTicks);
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (!CooldownManager.isEffectActive(player.getUniqueId(), "STUNNED")) {
            return;
        }
        Location from = event.getFrom();
        Location to = event.getTo();
        if (to != null && (from.getX() != to.getX() || from.getZ() != to.getZ())) {
            event.setTo(from);
        }
    }

    @EventHandler
    public void HitEvent(ProjectileHitEvent event) {
        if (event.getEntityType() != EntityType.SNOWBALL) {
            return;
        }
        Snowball snowball = (Snowball)event.getEntity();
        if (!snowball.getCustomName().equals("BoneSnowball") || event.getHitEntity() == null) {
            return;
        }
        Entity hit = event.getHitEntity();
        if (!(hit instanceof Player)) {
            return;
        }
        Player target = (Player)hit;
        this.stunPlayer(target, 100);
        CooldownManager.setDuration(target.getUniqueId(), "STUNNED", 5L);
    }

    @EventHandler
    public void onRightClick(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        if (!player.isSneaking()) {
            return;
        }
        if (!event.hasItem() || !event.getItem().hasItemMeta()) {
            return;
        }
        ItemMeta meta = event.getItem().getItemMeta();
        if (meta == null) {
            return;
        }
        if (meta.displayName() == null) {
            return;
        }
        String name = PlainTextComponentSerializer.plainText().serialize(event.getItem().displayName()).trim();
        if (!name.equals(PlainTextComponentSerializer.plainText().serialize(CreateItems.createBoneBlade().displayName()).trim())) {
            return;
        }
        if (CooldownManager.isOnCooldown(player.getUniqueId(), "Bone Cage")) {
            return;
        }
        CooldownManager.setCooldown(player.getUniqueId(), "Bone Cage", 60L);
        final Snowball snowball = (Snowball)player.launchProjectile(Snowball.class);
        snowball.setCustomName("BoneSnowball");
        snowball.setVisibleByDefault(false);
        snowball.setCustomNameVisible(false);
        snowball.setItem(new ItemStack(Material.BONE_MEAL));
        final ArrayList<ArmorStand> orbitingBones = new ArrayList<ArmorStand>();
        for (int i = 0; i < 5; ++i) {
            ArmorStand bone = (ArmorStand)player.getWorld().spawn(snowball.getLocation(), ArmorStand.class, stand -> {
                stand.setGravity(false);
                stand.setVisible(false);
                stand.setMarker(true);
                stand.setSmall(true);
                stand.setInvulnerable(true);
                stand.getEquipment().setHelmet(new ItemStack(Material.BONE));
            });
            orbitingBones.add(bone);
        }
        new BukkitRunnable(){
            int ticks = 0;

            public void run() {
                if (snowball.isDead() || !snowball.isValid()) {
                    orbitingBones.forEach(Entity::remove);
                    this.cancel();
                    return;
                }
                Location loc = snowball.getLocation();
                for (int i = 0; i < orbitingBones.size(); ++i) {
                    ArmorStand bone = (ArmorStand)orbitingBones.get(i);
                    double angle = (double)this.ticks / 5.0 + (double)i * (Math.PI * 2 / (double)orbitingBones.size());
                    double radius = 0.3 + (double)i * 0.05;
                    double x = loc.getX() + radius * Math.cos(angle);
                    double y = loc.getY() + 0.2 * Math.sin(angle * 2.0);
                    double z = loc.getZ() + radius * Math.sin(angle);
                    bone.teleport(new Location(loc.getWorld(), x, y, z));
                }
                ++this.ticks;
            }
        }.runTaskTimer((Plugin)this.plugin, 0L, 1L);
    }
}


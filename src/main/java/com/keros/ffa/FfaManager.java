package com.keros.ffa;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public final class FfaManager {
    private final JavaPlugin plugin;
    private final Set<UUID> activePlayers = new HashSet<>();
    private final Map<UUID, PlayerState> savedStates = new HashMap<>();
    private final Set<UUID> portalLocked = new HashSet<>();
    private final Random random = new Random();
    private List<ItemStack> kit = List.of();
    private Set<Material> portalBlocks = Set.of();
    private GameMode gameMode = GameMode.SURVIVAL;
    private boolean preventItemDrop = true;

    public FfaManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void reloadSettings() {
        preventItemDrop = plugin.getConfig().getBoolean("prevent-item-drop", true);
        gameMode = parseGameMode(plugin.getConfig().getString("game-mode", "SURVIVAL"));
        kit = parseKit(plugin.getConfig().getStringList("kit"));
        portalBlocks = parsePortalBlocks(plugin.getConfig().getStringList("portal-blocks"));
    }

    public boolean isActive(Player player) {
        return activePlayers.contains(player.getUniqueId());
    }

    public boolean preventItemDrop() {
        return preventItemDrop;
    }

    public String serverName() {
        return plugin.getConfig().getString("server-name", "FFA");
    }

    public boolean shouldEnterPortal(Player player) {
        UUID id = player.getUniqueId();
        if (activePlayers.contains(id)) {
            return false;
        }
        if (!isPortalLocation(player)) {
            portalLocked.remove(id);
            return false;
        }
        return !portalLocked.contains(id);
    }

    public void enterFfa(Player player) {
        UUID id = player.getUniqueId();
        if (activePlayers.contains(id)) {
            return;
        }

        savedStates.put(id, new PlayerState(
                player.getLocation(),
                player.getInventory().getContents(),
                player.getInventory().getArmorContents(),
                player.getGameMode()
        ));
        activePlayers.add(id);
        portalLocked.remove(id);
        player.getInventory().clear();
        player.setGameMode(gameMode);
        giveKit(player);
        player.teleport(randomSpawn(player));
    }

    public void returnToLobby(Player player) {
        UUID id = player.getUniqueId();
        if (!activePlayers.remove(id)) {
            return;
        }

        PlayerState state = savedStates.remove(id);
        portalLocked.add(id);
        if (state != null) {
            restore(player, state, true);
        }
    }

    public void restoreAll() {
        for (UUID id : activePlayers) {
            Player player = Bukkit.getPlayer(id);
            PlayerState state = savedStates.get(id);
            if (player != null && player.isOnline() && state != null) {
                restore(player, state, true);
                portalLocked.add(id);
            }
        }
        activePlayers.clear();
        savedStates.clear();
        portalLocked.clear();
    }

    public void handleDeath(PlayerDeathEvent event) {
        if (!isActive(event.getEntity())) {
            return;
        }
        event.getDrops().clear();
        event.setDroppedExp(0);
    }

    public void handleRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        UUID id = player.getUniqueId();
        if (!activePlayers.contains(id)) {
            return;
        }

        PlayerState state = savedStates.remove(id);
        activePlayers.remove(id);
        portalLocked.add(id);
        if (state == null) {
            return;
        }

        event.setRespawnLocation(state.location());
        restore(player, state, false);
        sendMessage(player, "died");
    }

    public List<String> onlinePlayerNames() {
        List<String> names = new ArrayList<>();
        for (UUID id : activePlayers) {
            Player player = Bukkit.getPlayer(id);
            if (player != null && player.isOnline()) {
                names.add(player.getName());
            }
        }
        names.sort(String::compareToIgnoreCase);
        return names;
    }

    public void sendMessage(CommandSender recipient, String key) {
        String message = plugin.getConfig().getString("messages." + key, key)
                .replace("{server}", serverName());
        recipient.sendMessage(Component.text(message, NamedTextColor.YELLOW));
    }

    private boolean isPortalLocation(Player player) {
        Block block = player.getLocation().getBlock();
        return portalBlocks.contains(block.getType())
                || portalBlocks.contains(block.getRelative(BlockFace.DOWN).getType());
    }

    private void restore(Player player, PlayerState state, boolean teleport) {
        player.getInventory().clear();
        player.getInventory().setContents(state.contents());
        player.getInventory().setArmorContents(state.armorContents());
        player.setGameMode(state.gameMode());
        if (teleport) {
            player.teleport(state.location());
        }
    }

    private Location randomSpawn(Player player) {
        List<String> spawns = plugin.getConfig().getStringList("spawns");
        if (spawns.isEmpty()) {
            return player.getWorld().getSpawnLocation();
        }

        String entry = spawns.get(random.nextInt(spawns.size()));
        String[] parts = entry.split(",");
        if (parts.length != 4) {
            plugin.getLogger().warning("Invalid spawn entry: " + entry);
            return player.getWorld().getSpawnLocation();
        }

        World world = Bukkit.getWorld(parts[0].trim());
        if (world == null) {
            plugin.getLogger().warning("Unknown spawn world: " + parts[0].trim());
            return player.getWorld().getSpawnLocation();
        }

        try {
            double x = Double.parseDouble(parts[1].trim());
            double y = Double.parseDouble(parts[2].trim());
            double z = Double.parseDouble(parts[3].trim());
            return new Location(world, x, y, z);
        } catch (NumberFormatException exception) {
            plugin.getLogger().warning("Invalid spawn coordinates: " + entry);
            return player.getWorld().getSpawnLocation();
        }
    }

    private void giveKit(Player player) {
        for (ItemStack item : kit) {
            player.getInventory().addItem(item.clone());
        }
    }

    private GameMode parseGameMode(String value) {
        try {
            return GameMode.valueOf(value.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            plugin.getLogger().warning("Invalid game-mode: " + value);
            return GameMode.SURVIVAL;
        }
    }

    private Set<Material> parsePortalBlocks(List<String> entries) {
        Set<Material> materials = new HashSet<>();
        for (String entry : entries) {
            Material material = Material.matchMaterial(entry.trim());
            if (material == null) {
                plugin.getLogger().warning("Invalid portal block: " + entry);
                continue;
            }
            materials.add(material);
        }
        return materials;
    }

    private List<ItemStack> parseKit(List<String> entries) {
        List<ItemStack> items = new ArrayList<>();
        for (String entry : entries) {
            String[] parts = entry.split(":");
            Material material = Material.matchMaterial(parts[0]);
            if (material == null || !material.isItem()) {
                plugin.getLogger().warning("Invalid kit material: " + parts[0]);
                continue;
            }

            int amount = 1;
            if (parts.length > 1) {
                try {
                    amount = Integer.parseInt(parts[1]);
                } catch (NumberFormatException exception) {
                    plugin.getLogger().warning("Invalid kit amount: " + entry);
                    continue;
                }
            }
            if (amount < 1) {
                plugin.getLogger().warning("Invalid kit amount: " + entry);
                continue;
            }
            items.add(new ItemStack(material, amount));
        }
        return items;
    }
}

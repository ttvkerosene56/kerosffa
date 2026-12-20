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
import com.keros.ffa.altar.AltarItems;
import com.keros.ffa.premium.KitManager;

public final class FfaManager {
    private final JavaPlugin plugin;
    private final Set<UUID> activePlayers = new HashSet<>();
    private final Map<UUID, PlayerState> savedStates = new HashMap<>();
    private final Set<UUID> portalLocked = new HashSet<>();
    private final Random random = new Random();
    private List<ItemStack> kit = List.of();
    private Location portalFrom;
    private Location portalTo;
    private Location lobbySpawn;
    private GameMode gameMode = GameMode.SURVIVAL;
    private boolean preventItemDrop = true;
    private KitManager kitManager;

    public FfaManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void setKitManager(KitManager kitManager) {
        this.kitManager = kitManager;
    }

    public void reloadSettings() {
        preventItemDrop = plugin.getConfig().getBoolean("prevent-item-drop", true);
        gameMode = parseGameMode(plugin.getConfig().getString("game-mode", "SURVIVAL"));
        kit = parseKit(plugin.getConfig().getStringList("kit"));
        portalFrom = parseLocation(plugin.getConfig().getString("portal-from"));
        portalTo = parseLocation(plugin.getConfig().getString("portal-to"));
        lobbySpawn = parseLocation(plugin.getConfig().getString("lobby-spawn"));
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

    public void setPortal(Location from, Location to) {
        portalFrom = from;
        portalTo = to;
        plugin.getConfig().set("portal-from", LocationParser.format(from));
        plugin.getConfig().set("portal-to", LocationParser.format(to));
        plugin.saveConfig();
    }

    public void setLobbySpawn(Location location) {
        lobbySpawn = location;
        plugin.getConfig().set("lobby-spawn", LocationParser.format(location));
        plugin.saveConfig();
    }

    public void addSpawn(Location location) {
        List<String> spawns = new ArrayList<>(plugin.getConfig().getStringList("spawns"));
        String entry = LocationParser.format(location);
        if (!spawns.contains(entry)) {
            spawns.add(entry);
            plugin.getConfig().set("spawns", spawns);
            plugin.saveConfig();
        }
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
        // A premium kit picked in the lobby replaces the default kit.
        if (kitManager == null || !kitManager.deliverPending(player)) {
            giveKit(player);
        }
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
            Location destination = lobbySpawn != null ? lobbySpawn : state.location();
            restore(player, state, destination);
        }
    }

    public void restoreAll() {
        for (UUID id : activePlayers) {
            Player player = Bukkit.getPlayer(id);
            PlayerState state = savedStates.get(id);
            if (player != null && player.isOnline() && state != null) {
                Location destination = lobbySpawn != null ? lobbySpawn : state.location();
                restore(player, state, destination);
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

        Location destination = lobbySpawn != null ? lobbySpawn : state.location();
        event.setRespawnLocation(destination);
        restore(player, state, null);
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
        if (portalFrom == null || portalTo == null || !portalFrom.getWorld().equals(portalTo.getWorld())) {
            return false;
        }

        Block block = player.getLocation().getBlock();
        return isInPortalRegion(block) || isInPortalRegion(block.getRelative(BlockFace.DOWN));
    }

    private boolean isInPortalRegion(Block block) {
        if (!block.getWorld().equals(portalFrom.getWorld())) {
            return false;
        }

        int minX = Math.min(portalFrom.getBlockX(), portalTo.getBlockX());
        int maxX = Math.max(portalFrom.getBlockX(), portalTo.getBlockX());
        int minY = Math.min(portalFrom.getBlockY(), portalTo.getBlockY());
        int maxY = Math.max(portalFrom.getBlockY(), portalTo.getBlockY());
        int minZ = Math.min(portalFrom.getBlockZ(), portalTo.getBlockZ());
        int maxZ = Math.max(portalFrom.getBlockZ(), portalTo.getBlockZ());

        return block.getX() >= minX && block.getX() <= maxX
                && block.getY() >= minY && block.getY() <= maxY
                && block.getZ() >= minZ && block.getZ() <= maxZ;
    }

    private void restore(Player player, PlayerState state, Location destination) {
        player.getInventory().clear();
        player.getInventory().setContents(state.contents());
        player.getInventory().setArmorContents(state.armorContents());
        player.setGameMode(state.gameMode());
        if (destination != null) {
            player.teleport(destination);
        }
    }

    private Location randomSpawn(Player player) {
        List<String> spawns = plugin.getConfig().getStringList("spawns");
        if (spawns.isEmpty()) {
            return player.getWorld().getSpawnLocation();
        }

        String entry = spawns.get(random.nextInt(spawns.size()));
        Location spawn = parseLocation(entry);
        if (spawn == null) {
            plugin.getLogger().warning("Invalid spawn entry: " + entry);
            return player.getWorld().getSpawnLocation();
        }
        return spawn;
    }

    private Location parseLocation(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        String[] parts = value.split(",");
        if (parts.length != 4) {
            return null;
        }

        World world = Bukkit.getWorld(parts[0].trim());
        if (world == null) {
            return null;
        }

        try {
            double x = Double.parseDouble(parts[1].trim());
            double y = Double.parseDouble(parts[2].trim());
            double z = Double.parseDouble(parts[3].trim());
            return new Location(world, x, y, z);
        } catch (NumberFormatException exception) {
            return null;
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

    private List<ItemStack> parseKit(List<String> entries) {
        List<ItemStack> items = new ArrayList<>();
        for (String entry : entries) {
            if (AltarItems.isAltarEntry(entry)) {
                ItemStack altarItem = AltarItems.parse(entry, plugin.getLogger());
                if (altarItem != null) {
                    items.add(altarItem);
                }
                continue;
            }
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

package com.keros.ffa;

import java.util.List;
import java.util.Locale;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class FfaCommand implements CommandExecutor {
    private final KerosFFA plugin;
    private final FfaManager manager;

    public FfaCommand(KerosFFA plugin, FfaManager manager) {
        this.plugin = plugin;
        this.manager = manager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendUsage(sender);
            return true;
        }

        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "list" -> list(sender);
            case "reload" -> reload(sender);
            case "portal" -> portal(sender, args);
            case "spawn" -> spawn(sender, args);
            default -> sendUsage(sender);
        }
        return true;
    }

    private void list(CommandSender sender) {
        if (!sender.hasPermission("kerosffa.list")) {
            sendNoPermission(sender);
            return;
        }

        List<String> names = manager.onlinePlayerNames();
        if (names.isEmpty()) {
            manager.sendMessage(sender, "no-players");
            return;
        }

        String message = plugin.getConfig().getString("messages.player-list", "Online players ({count}): {players}")
                .replace("{server}", manager.serverName())
                .replace("{count}", String.valueOf(names.size()))
                .replace("{players}", String.join(", ", names));
        sender.sendMessage(Component.text(message, NamedTextColor.YELLOW));
    }

    private void reload(CommandSender sender) {
        if (!sender.hasPermission("kerosffa.reload")) {
            sendNoPermission(sender);
            return;
        }

        plugin.reloadConfig();
        manager.reloadSettings();
        plugin.reloadPremium();
        plugin.reloadLeaderboard();
        manager.sendMessage(sender, "reloaded");
    }

    private void portal(CommandSender sender, String[] args) {
        if (!sender.hasPermission("kerosffa.admin")) {
            sendNoPermission(sender);
            return;
        }
        if (!(sender instanceof Player player)) {
            sendPlayerOnly(sender);
            return;
        }
        if (args.length != 8 || !args[1].equalsIgnoreCase("set")) {
            sendPortalUsage(sender);
            return;
        }

        Location from = LocationParser.parse(player, args, 2);
        Location to = LocationParser.parse(player, args, 5);
        if (from == null || to == null) {
            sendPortalUsage(sender);
            return;
        }

        manager.setPortal(from, to);
        manager.sendMessage(sender, "portal-set");
    }

    private void spawn(CommandSender sender, String[] args) {
        if (!sender.hasPermission("kerosffa.admin")) {
            sendNoPermission(sender);
            return;
        }
        if (!(sender instanceof Player player)) {
            sendPlayerOnly(sender);
            return;
        }
        if (args.length != 5 || !args[1].equalsIgnoreCase("add")) {
            sendSpawnUsage(sender);
            return;
        }

        Location location = LocationParser.parse(player, args, 2);
        if (location == null) {
            sendSpawnUsage(sender);
            return;
        }

        manager.addSpawn(location);
        manager.sendMessage(sender, "spawn-added");
    }

    private void sendPlayerOnly(CommandSender sender) {
        sender.sendMessage(Component.text("Only players can use this command.", NamedTextColor.RED));
    }

    private void sendNoPermission(CommandSender sender) {
        sender.sendMessage(Component.text("You do not have permission to do that.", NamedTextColor.RED));
    }

    private void sendUsage(CommandSender sender) {
        sender.sendMessage(Component.text("Usage: /ffa <list|reload|portal|spawn>", NamedTextColor.YELLOW));
    }

    private void sendPortalUsage(CommandSender sender) {
        sender.sendMessage(Component.text(
                "Usage: /ffa portal set <x1> <y1> <z1> <x2> <y2> <z2>",
                NamedTextColor.YELLOW
        ));
    }

    private void sendSpawnUsage(CommandSender sender) {
        sender.sendMessage(Component.text("Usage: /ffa spawn add <x> <y> <z>", NamedTextColor.YELLOW));
    }
}

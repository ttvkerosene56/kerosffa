package com.keros.ffa;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class LobbyCommand implements CommandExecutor {
    private final FfaManager manager;

    public LobbyCommand(FfaManager manager) {
        this.manager = manager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("kerosffa.admin")) {
            sender.sendMessage(Component.text("You do not have permission to do that.", NamedTextColor.RED));
            return true;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("Only players can use this command.", NamedTextColor.RED));
            return true;
        }
        if (args.length != 4 || !args[0].equalsIgnoreCase("set")) {
            sendUsage(sender);
            return true;
        }

        Location location = LocationParser.parse(player, args, 1);
        if (location == null) {
            sendUsage(sender);
            return true;
        }

        manager.setLobbySpawn(location);
        manager.sendMessage(sender, "lobby-set");
        return true;
    }

    private void sendUsage(CommandSender sender) {
        sender.sendMessage(Component.text("Usage: /lobby set <x> <y> <z>", NamedTextColor.YELLOW));
    }
}

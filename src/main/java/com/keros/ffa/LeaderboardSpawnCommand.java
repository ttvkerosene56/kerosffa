package com.keros.ffa;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class LeaderboardSpawnCommand implements CommandExecutor {
    private final LeaderboardManager manager;

    public LeaderboardSpawnCommand(LeaderboardManager manager) {
        this.manager = manager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("kerosffa.admin")) {
            sender.sendMessage(Component.text("You do not have permission to do that.", NamedTextColor.RED));
            return true;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("remove")) {
            manager.clearSpawn();
            sender.sendMessage(Component.text("Lobby leaderboard removed.", NamedTextColor.YELLOW));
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

        manager.setSpawn(location);
        sender.sendMessage(Component.text("Lobby leaderboard spawn updated.", NamedTextColor.YELLOW));
        return true;
    }

    private void sendUsage(CommandSender sender) {
        sender.sendMessage(Component.text(
                "Usage: /leaderboardspawn set <x> <y> <z> | /leaderboardspawn remove",
                NamedTextColor.YELLOW
        ));
    }
}

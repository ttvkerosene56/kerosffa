package com.keros.ffa;

import java.util.List;
import java.util.Locale;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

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
        manager.sendMessage(sender, "reloaded");
    }

    private void sendNoPermission(CommandSender sender) {
        sender.sendMessage(Component.text("You do not have permission to do that.", NamedTextColor.RED));
    }

    private void sendUsage(CommandSender sender) {
        sender.sendMessage(Component.text("Usage: /ffa <list|reload>", NamedTextColor.YELLOW));
    }
}

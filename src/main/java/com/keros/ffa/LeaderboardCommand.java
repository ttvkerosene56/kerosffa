package com.keros.ffa;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public final class LeaderboardCommand implements CommandExecutor {
    private final LeaderboardManager manager;

    public LeaderboardCommand(LeaderboardManager manager) {
        this.manager = manager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        manager.show(sender);
        return true;
    }
}

package com.keros.ffa.premium;

import java.util.List;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

/** /daily (claim now) and /daily info (rewards of each rank) */
public final class DailyCommand implements TabExecutor {
    private final PremiumConfig config;
    private final DailyManager daily;

    public DailyCommand(PremiumConfig config, DailyManager daily) {
        this.config = config;
        this.daily = daily;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("info")) {
            daily.sendInfo(sender);
            return true;
        }
        if (!(sender instanceof Player player)) {
            config.send(sender, "player-only");
            return true;
        }
        if (!player.hasPermission("kerosffa.daily")) {
            config.send(sender, "no-permission");
            return true;
        }
        daily.claim(player, false);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        return args.length == 1 && "info".startsWith(args[0].toLowerCase()) ? List.of("info") : List.of();
    }
}

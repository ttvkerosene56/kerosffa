package com.keros.ffa.premium;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

/** /rank, /rank list, /rank get <player>, /rank set <player> <rank|none> */
public final class RankCommand implements TabExecutor {
    private final PremiumConfig config;
    private final RankManager ranks;

    public RankCommand(PremiumConfig config, RankManager ranks) {
        this.config = config;
        this.ranks = ranks;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            if (sender instanceof Player player) {
                config.send(player, "rank-own", "rank", KitManager.d(ranks.display(ranks.rankOf(player))));
            } else {
                config.send(sender, "player-only");
            }
            return true;
        }

        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "list" -> {
                List<String> names = new ArrayList<>();
                ranks.ids().forEach(id -> names.add(ranks.display(id) + "&e"));
                config.send(sender, "rank-list", "ranks", String.join(", ", names));
            }
            case "get" -> {
                if (args.length != 2) {
                    sender.sendMessage("Usage: /rank get <player>");
                    return true;
                }
                OfflinePlayer target = PlayerLookup.find(args[1]);
                if (target == null) {
                    config.send(sender, "player-not-found", "player", args[1]);
                    return true;
                }
                String rank = target instanceof Player online
                        ? ranks.rankOf(online)
                        : ranks.storedRank(target.getUniqueId());
                config.send(sender, "rank-get", "player", args[1], "rank", KitManager.d(ranks.display(rank)));
            }
            case "set" -> {
                if (!sender.hasPermission("kerosffa.admin")) {
                    config.send(sender, "no-permission");
                    return true;
                }
                if (args.length != 3) {
                    sender.sendMessage("Usage: /rank set <player> <rank|none>");
                    return true;
                }
                OfflinePlayer target = PlayerLookup.find(args[1]);
                if (target == null) {
                    config.send(sender, "player-not-found", "player", args[1]);
                    return true;
                }
                boolean clear = args[2].equalsIgnoreCase("none");
                String rank = clear ? null : ranks.resolve(args[2]);
                if (!clear && rank == null) {
                    config.send(sender, "rank-unknown", "rank", args[2]);
                    return true;
                }
                ranks.setRank(target.getUniqueId(), rank);
                String display = KitManager.d(ranks.display(rank));
                config.send(sender, "rank-set", "player", args[1], "rank", display);
                if (target instanceof Player online) {
                    config.send(online, "rank-received", "rank", display);
                }
            }
            default -> sender.sendMessage("Usage: /rank [list|get <player>|set <player> <rank|none>]");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> out = new ArrayList<>();
        if (args.length == 1) {
            out.addAll(List.of("list", "get"));
            if (sender.hasPermission("kerosffa.admin")) {
                out.add("set");
            }
        } else if (args.length == 2 && !args[0].equalsIgnoreCase("list")) {
            Bukkit.getOnlinePlayers().forEach(p -> out.add(p.getName()));
        } else if (args.length == 3 && args[0].equalsIgnoreCase("set")) {
            for (String id : ranks.ids()) {
                out.add(id);
                out.add(ranks.plainName(id).replace(' ', '_'));
            }
            out.add("none");
        }
        String prefix = args[args.length - 1].toLowerCase(Locale.ROOT);
        out.removeIf(s -> !s.toLowerCase(Locale.ROOT).startsWith(prefix));
        return out;
    }
}

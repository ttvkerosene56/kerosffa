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

/** /kit, /kit <name>, /kit give <player> <kit> [amount], /kit reset <player> <kit> */
public final class KitCommand implements TabExecutor {
    private final PremiumConfig config;
    private final KitManager kits;

    public KitCommand(PremiumConfig config, KitManager kits) {
        this.config = config;
        this.kits = kits;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length > 0) {
            String sub = args[0].toLowerCase(Locale.ROOT);
            if (sub.equals("give") || sub.equals("reset")) {
                admin(sender, sub, args);
                return true;
            }
        }

        if (!(sender instanceof Player player)) {
            config.send(sender, "player-only");
            return true;
        }
        if (!player.hasPermission("kerosffa.kit")) {
            config.send(sender, "no-permission");
            return true;
        }

        if (args.length == 0) {
            kits.openMenu(player);
            return true;
        }
        Kit kit = kits.get(args[0]);
        if (kit == null) {
            config.send(player, "kit-unknown", "kit", args[0]);
            return true;
        }
        kits.claimAndNotify(player, kit);
        return true;
    }

    private void admin(CommandSender sender, String sub, String[] args) {
        if (!sender.hasPermission("kerosffa.admin")) {
            config.send(sender, "no-permission");
            return;
        }
        if (args.length < 3 || args.length > 4 || (args.length == 4 && !sub.equals("give"))) {
            sender.sendMessage("Usage: /kit give <player> <kit> [amount]  |  /kit reset <player> <kit>");
            return;
        }
        OfflinePlayer target = PlayerLookup.find(args[1]);
        if (target == null) {
            config.send(sender, "player-not-found", "player", args[1]);
            return;
        }
        Kit kit = kits.get(args[2]);
        if (kit == null) {
            config.send(sender, "kit-unknown", "kit", args[2]);
            return;
        }
        if (sub.equals("give")) {
            int amount = 1;
            if (args.length == 4) {
                try {
                    amount = Integer.parseInt(args[3]);
                } catch (NumberFormatException exception) {
                    amount = 0;
                }
                if (amount < 1) {
                    sender.sendMessage("Amount must be a positive number.");
                    return;
                }
            }
            kits.giveVouchers(target.getUniqueId(), kit, amount);
            config.send(sender, "admin-given", "player", args[1], "kit", KitManager.d(kit.display()),
                    "amount", String.valueOf(amount));
        } else {
            kits.resetCooldown(target.getUniqueId(), kit);
            config.send(sender, "admin-reset", "player", args[1], "kit", KitManager.d(kit.display()));
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> out = new ArrayList<>();
        boolean admin = sender.hasPermission("kerosffa.admin");
        if (args.length == 1) {
            kits.all().forEach(kit -> out.add(kit.id()));
            if (admin) {
                out.add("give");
                out.add("reset");
            }
        } else if (admin && args.length == 2) {
            Bukkit.getOnlinePlayers().forEach(p -> out.add(p.getName()));
        } else if (admin && args.length == 3) {
            kits.all().forEach(kit -> out.add(kit.id()));
        }
        String prefix = args[args.length - 1].toLowerCase(Locale.ROOT);
        out.removeIf(s -> !s.toLowerCase(Locale.ROOT).startsWith(prefix));
        return out;
    }
}

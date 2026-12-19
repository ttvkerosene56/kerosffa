package com.keros.ffa.premium;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

/**
 * /crate keys [player] | list | open <crate>
 * admin: /crate give <player> <crate> [amount] | take <player> <crate> [amount] | set <crate> | remove
 */
public final class CrateCommand implements TabExecutor {
    private static final String USAGE = "Usage: /crate <keys|list|open|give|take|set|remove>";

    private final PremiumConfig config;
    private final CrateManager crates;

    public CrateCommand(PremiumConfig config, CrateManager crates) {
        this.config = config;
        this.crates = crates;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(USAGE);
            return true;
        }

        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "keys" -> keys(sender, args);
            case "list" -> {
                List<String> names = new ArrayList<>();
                crates.all().forEach(crate -> names.add(crate.display() + "&e"));
                config.send(sender, "crate-list", "crates", String.join(", ", names));
            }
            case "open" -> open(sender, args);
            case "give" -> adjust(sender, args, true);
            case "take" -> adjust(sender, args, false);
            case "set" -> set(sender, args);
            case "remove" -> remove(sender);
            default -> sender.sendMessage(USAGE);
        }
        return true;
    }

    private void keys(CommandSender sender, String[] args) {
        UUID id;
        if (args.length > 1) {
            if (!sender.hasPermission("kerosffa.admin")) {
                config.send(sender, "no-permission");
                return;
            }
            OfflinePlayer target = PlayerLookup.find(args[1]);
            if (target == null) {
                config.send(sender, "player-not-found", "player", args[1]);
                return;
            }
            id = target.getUniqueId();
        } else if (sender instanceof Player player) {
            id = player.getUniqueId();
        } else {
            config.send(sender, "player-only");
            return;
        }

        config.send(sender, "crate-keys-header");
        for (CrateManager.Crate crate : crates.all()) {
            config.send(sender, "crate-keys-line", "crate", KitManager.d(crate.display()),
                    "amount", String.valueOf(crates.keys(id, crate)));
        }
    }

    private void open(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            config.send(sender, "player-only");
            return;
        }
        CrateManager.Crate crate = args.length > 1 ? crates.get(args[1]) : null;
        if (crate == null) {
            config.send(sender, "crate-unknown", "crate", args.length > 1 ? args[1] : "");
            return;
        }
        crates.openMenu(player, crate);
    }

    private void adjust(CommandSender sender, String[] args, boolean give) {
        if (!sender.hasPermission("kerosffa.admin")) {
            config.send(sender, "no-permission");
            return;
        }
        if (args.length < 3 || args.length > 4) {
            sender.sendMessage("Usage: /crate " + (give ? "give" : "take") + " <player> <crate> [amount]");
            return;
        }
        OfflinePlayer target = PlayerLookup.find(args[1]);
        if (target == null) {
            config.send(sender, "player-not-found", "player", args[1]);
            return;
        }
        CrateManager.Crate crate = crates.get(args[2]);
        if (crate == null) {
            config.send(sender, "crate-unknown", "crate", args[2]);
            return;
        }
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

        String crateText = KitManager.d(crate.display());
        if (give) {
            crates.giveKeys(target.getUniqueId(), crate, amount);
            config.send(sender, "keys-given", "player", args[1], "amount", String.valueOf(amount), "crate", crateText);
            if (target instanceof Player online) {
                config.send(online, "keys-received", "amount", String.valueOf(amount), "crate", crateText);
            }
        } else {
            int taken = crates.takeKeys(target.getUniqueId(), crate, amount);
            config.send(sender, "keys-taken", "player", args[1], "amount", String.valueOf(taken), "crate", crateText);
        }
    }

    private void set(CommandSender sender, String[] args) {
        if (!sender.hasPermission("kerosffa.admin")) {
            config.send(sender, "no-permission");
            return;
        }
        if (!(sender instanceof Player player)) {
            config.send(sender, "player-only");
            return;
        }
        CrateManager.Crate crate = args.length > 1 ? crates.get(args[1]) : null;
        if (crate == null) {
            config.send(sender, "crate-unknown", "crate", args.length > 1 ? args[1] : "");
            return;
        }
        Block target = player.getTargetBlockExact(6);
        if (target == null || target.getType() == Material.AIR) {
            config.send(sender, "crate-no-block");
            return;
        }
        crates.setBlock(target, crate);
        config.send(sender, "crate-set", "crate", KitManager.d(crate.display()));
    }

    private void remove(CommandSender sender) {
        if (!sender.hasPermission("kerosffa.admin")) {
            config.send(sender, "no-permission");
            return;
        }
        if (!(sender instanceof Player player)) {
            config.send(sender, "player-only");
            return;
        }
        Block target = player.getTargetBlockExact(6);
        if (target != null && crates.removeBlock(target)) {
            config.send(sender, "crate-removed");
        } else {
            config.send(sender, "crate-not-here");
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> out = new ArrayList<>();
        boolean admin = sender.hasPermission("kerosffa.admin");
        if (args.length == 1) {
            out.addAll(List.of("keys", "list", "open"));
            if (admin) {
                out.addAll(List.of("give", "take", "set", "remove"));
            }
        } else if (args.length == 2) {
            String sub = args[0].toLowerCase(Locale.ROOT);
            if (admin && (sub.equals("give") || sub.equals("take") || sub.equals("keys"))) {
                Bukkit.getOnlinePlayers().forEach(p -> out.add(p.getName()));
            } else if (sub.equals("open") || (sub.equals("set") && admin)) {
                crates.all().forEach(crate -> out.add(crate.id()));
            }
        } else if (args.length == 3 && admin
                && (args[0].equalsIgnoreCase("give") || args[0].equalsIgnoreCase("take"))) {
            crates.all().forEach(crate -> out.add(crate.id()));
        }
        String prefix = args[args.length - 1].toLowerCase(Locale.ROOT);
        out.removeIf(s -> !s.toLowerCase(Locale.ROOT).startsWith(prefix));
        return out;
    }
}

package com.keros.ffa;

import org.bukkit.Location;
import org.bukkit.entity.Player;

public final class LocationParser {
    private LocationParser() {
    }

    public static Location parse(Player player, String[] args, int offset) {
        if (args.length < offset + 3) {
            return null;
        }
        try {
            double x = Double.parseDouble(args[offset]);
            double y = Double.parseDouble(args[offset + 1]);
            double z = Double.parseDouble(args[offset + 2]);
            return new Location(player.getWorld(), x, y, z);
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    public static String format(Location location) {
        return location.getWorld().getName() + ","
                + location.getX() + ","
                + location.getY() + ","
                + location.getZ();
    }
}

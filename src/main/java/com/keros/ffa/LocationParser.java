package com.keros.ffa;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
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

    public static Location parse(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        String[] parts = value.split(",");
        if (parts.length != 4) {
            return null;
        }

        World world = Bukkit.getWorld(parts[0].trim());
        if (world == null) {
            return null;
        }

        try {
            double x = Double.parseDouble(parts[1].trim());
            double y = Double.parseDouble(parts[2].trim());
            double z = Double.parseDouble(parts[3].trim());
            return new Location(world, x, y, z);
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

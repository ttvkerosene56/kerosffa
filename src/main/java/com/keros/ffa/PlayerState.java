package com.keros.ffa;

import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;

public record PlayerState(
        Location location,
        ItemStack[] contents,
        ItemStack[] armorContents,
        GameMode gameMode
) {
}

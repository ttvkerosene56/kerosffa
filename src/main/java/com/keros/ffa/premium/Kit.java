package com.keros.ffa.premium;

import java.util.List;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public record Kit(
        String id,
        String display,
        Material icon,
        String rank,
        long cooldownSeconds,
        boolean crateOnly,
        List<ItemStack> items
) {
}

package com.kartersanamo.rank;

import org.bukkit.Material;

import java.util.List;

/**
 * One rank defined in {@code plugins/Rank/config.yml}.
 */
public record Rank(
        String id,
        String displayName,
        String group,
        int weight,
        String inherit,
        boolean staff,
        String prefix,
        String color,
        Material material,
        List<String> aliases
) {

    public boolean playerRank() {
        return !staff;
    }

    public String coloredName() {
        return color + displayName;
    }
}

package com.kartersanamo.rank;

import org.bukkit.ChatColor;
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
        List<String> aliases,
        List<String> perks,
        List<String> commands
) {

    public boolean playerRank() {
        return "player".equalsIgnoreCase(group);
    }

    public boolean cosmetic() {
        return "cosmetic".equalsIgnoreCase(group);
    }

    public String coloredName() {
        return color + displayName;
    }

    public String tagFormat() {
        return color + "&l" + displayName;
    }

    public String formattedName(String ign) {
        return tagFormat() + " &r&f" + ign;
    }

    public String nametagPrefix() {
        String translatedColor = ChatColor.translateAlternateColorCodes('&', color == null ? "&f" : color);
        String name = displayName == null ? id : displayName;
        String full = translatedColor + ChatColor.BOLD + name + " " + ChatColor.RESET + ChatColor.WHITE;
        if (full.length() <= 16) {
            return full;
        }
        String noBold = translatedColor + name + " " + ChatColor.RESET + ChatColor.WHITE;
        if (noBold.length() <= 16) {
            return noBold;
        }
        int room = 16 - translatedColor.length() - 5;
        String clipped = name.substring(0, Math.min(name.length(), Math.max(0, room)));
        return RankManager.clipPrefix(translatedColor + clipped + " " + ChatColor.RESET + ChatColor.WHITE);
    }
}

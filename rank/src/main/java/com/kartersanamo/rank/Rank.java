package com.kartersanamo.rank;

import com.kartersanamo.core.util.ColorUtil;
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
        return media();
    }

    public boolean media() {
        return "media".equalsIgnoreCase(group) || "cosmetic".equalsIgnoreCase(group);
    }

    public String coloredName() {
        return tagFormat();
    }

    public String tagFormat() {
        if (prefix != null && !prefix.isBlank()) {
            return prefix.stripTrailing();
        }
        return "&8&l<" + (color == null ? "&f" : color) + "&l" + (displayName == null ? id : displayName) + "&8&l>";
    }

    public String formattedName(String ign) {
        return tagFormat() + " &r" + color + ign;
    }

    public String nametagPrefix() {
        String raw = (prefix != null && !prefix.isBlank())
                ? prefix
                : tagFormat() + " ";
        String translated = ColorUtil.translate(raw);
        if (!translated.endsWith(" ")) {
            translated += " ";
        }
        String resetWhite = String.valueOf(ChatColor.RESET) + ChatColor.WHITE;
        if (translated.length() + resetWhite.length() <= 16) {
            return translated + resetWhite;
        }
        if (translated.length() <= 16) {
            return translated;
        }
        String noBold = translated.replace(String.valueOf(ChatColor.BOLD), "");
        if (noBold.length() + resetWhite.length() <= 16) {
            return noBold + resetWhite;
        }
        if (noBold.length() <= 16) {
            return noBold;
        }
        return RankManager.clipPrefix(noBold);
    }
}

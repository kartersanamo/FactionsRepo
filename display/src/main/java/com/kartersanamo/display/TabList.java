package com.kartersanamo.display;

import com.kartersanamo.core.util.Brand;
import com.kartersanamo.core.util.BungeeUtil;
import com.kartersanamo.rank.RankAPI;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

final class TabList {

    private TabList() {
    }

    static void update(Player player) {
        if (player == null || !player.isOnline()) {
            return;
        }

        ChatColor primary = Brand.getPrimaryColor();
        ChatColor secondary = Brand.getSecondaryColor();
        String header = primary + "" + ChatColor.BOLD + Sidebar.realmTitle()
                + "\n" + ChatColor.GRAY + Brand.getServerIP();

        int ping = player.spigot().getPing();
        double tps = Math.min(20.0D, Bukkit.spigot().getTPS()[0]);
        String footer = secondary + "Online: " + ChatColor.WHITE + Bukkit.getOnlinePlayers().size()
                + primary + " // " + secondary + ping + "ms"
                + primary + " // " + secondary + String.format("%.1f", tps) + " TPS";

        player.setPlayerListHeaderFooter(
                TextComponent.fromLegacyText(header),
                TextComponent.fromLegacyText(footer)
        );
    }

    static void updateHub(Player player) {
        if (player == null || !player.isOnline()) {
            return;
        }

        ChatColor primary = Brand.getPrimaryColor();
        ChatColor secondary = Brand.getSecondaryColor();

        String header = primary + "" + ChatColor.BOLD + Brand.getServerName() +
                "\n" + ChatColor.GRAY + Brand.getServerIP();

        int ping = player.spigot().getPing();
        double tps = Math.min(20.0D, Bukkit.spigot().getTPS()[0]);

        String footer = secondary + "Hub" + primary + " // " + secondary + ping + "ms"
                + primary + " // " + secondary + String.format("%.1f", tps) + " TPS"
                + "\n" + primary + BungeeUtil.getNetworkPlayerCount() + " players globally, "
                + BungeeUtil.getPlayerCount("hub") + " connected here";
        player.setPlayerListHeaderFooter(
                TextComponent.fromLegacyText(header),
                TextComponent.fromLegacyText(footer)
        );

        player.setPlayerListName(RankAPI.getFormattedName(player));
    }
}

package com.kartersanamo.display;

import com.kartersanamo.core.util.Brand;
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
        String header = primary + "" + ChatColor.BOLD + title()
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

    private static String title() {
        if (!Bukkit.getPluginManager().isPluginEnabled("FactionsRealm")) {
            return "Factions: " + Brand.getServerName();
        }
        return RealmHook.title();
    }
}

package com.kartersanamo.hub;

import com.kartersanamo.core.util.BungeeUtil;
import com.kartersanamo.core.util.ServerBrandingUtil;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public final class HubTab {

    private HubTab() {
    }

    public static void update(Player player) {
        if (player == null || !player.isOnline()) {
            return;
        }

        ChatColor primary = ServerBrandingUtil.getPrimaryColor();
        ChatColor secondary = ServerBrandingUtil.getSecondaryColor();

        String header = primary + "" + ChatColor.BOLD + ServerBrandingUtil.getServerName() +
                "\n" + ChatColor.GRAY + ServerBrandingUtil.getServerIP();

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

        // todo support ranks here
        player.setPlayerListName(ChatColor.GREEN + player.getName());
    }
}

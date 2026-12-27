package com.kartersanamo.hub;

import com.kartersanamo.core.util.Brand;
import com.kartersanamo.core.util.BungeeUtil;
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

        player.setPlayerListName(tabColor(player) + player.getName());
    }

    private static ChatColor tabColor(Player player) {
        if (player == null || !Bukkit.getPluginManager().isPluginEnabled("Rank")) {
            return ChatColor.GREEN;
        }
        try {
            Class<?> api = Class.forName("com.kartersanamo.rank.RankAPI");
            Object raw = api.getMethod("getColor", java.util.UUID.class).invoke(null, player.getUniqueId());
            if (raw == null) {
                return ChatColor.GREEN;
            }
            String translated = ChatColor.translateAlternateColorCodes('&', String.valueOf(raw));
            if (translated.isEmpty()) {
                return ChatColor.GREEN;
            }
            ChatColor color = ChatColor.getByChar(translated.charAt(translated.length() - 1));
            return color == null ? ChatColor.GREEN : color;
        } catch (ReflectiveOperationException ignored) {
            return ChatColor.GREEN;
        }
    }
}

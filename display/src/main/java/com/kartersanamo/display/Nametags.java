package com.kartersanamo.display;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

final class Nametags {

    private Nametags() {
    }

    static void apply(Player player) {
        if (player == null || !player.isOnline()) {
            return;
        }
        if (!Bukkit.getPluginManager().isPluginEnabled("Rank")) {
            return;
        }
        String formatted = RankHook.formattedName(player);
        player.setDisplayName(formatted);
        player.setPlayerListName(formatted);
    }

    static void clear(Player player) {
        if (player == null) {
            return;
        }
        player.setDisplayName(player.getName());
        player.setPlayerListName(player.getName());
    }

    static void refresh() {
        if (!Bukkit.getPluginManager().isPluginEnabled("Rank")) {
            return;
        }
        for (Player player : Bukkit.getOnlinePlayers()) {
            apply(player);
        }
        RankHook.refreshNametags();
    }
}

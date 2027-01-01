package com.kartersanamo.display;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

final class DisplayListener implements Listener {

    private final DisplayPlugin plugin;

    DisplayListener(DisplayPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        plugin.apply(event.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        Sidebar.hide(player);
        Nametags.clear(player);
        Nametags.refresh();
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        if (!Bukkit.getPluginManager().isPluginEnabled("Rank")) {
            return;
        }
        Player player = event.getPlayer();
        String formatted = RankHook.formattedName(player);
        String message = event.getMessage().replace("%", "%%");
        event.setFormat(formatted + "§7: §f" + message);
    }
}

package com.kartersanamo.display.listener;

import com.kartersanamo.display.DisplayPlugin;
import com.kartersanamo.display.Nametags;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public final class DisplayListener implements Listener {

    private final DisplayPlugin plugin;

    public DisplayListener(DisplayPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        plugin.apply(event.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        plugin.hide(player);
        Nametags.clear(player);
        Nametags.refresh();
    }
}

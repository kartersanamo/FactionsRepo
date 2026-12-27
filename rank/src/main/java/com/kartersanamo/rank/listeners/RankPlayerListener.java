package com.kartersanamo.rank.listeners;

import com.kartersanamo.rank.RankDisplay;
import com.kartersanamo.rank.RankManager;
import com.kartersanamo.rank.event.PlayerRankChangeEvent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public final class RankPlayerListener implements Listener {

    private final RankManager rankManager;
    private final RankDisplay display;

    public RankPlayerListener(RankManager rankManager, RankDisplay display) {
        this.rankManager = rankManager;
        this.display = display;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        rankManager.load(player);
        display.apply(player);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        display.clear(event.getPlayer());
        rankManager.unload(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onRankChange(PlayerRankChangeEvent event) {
        Player player = Bukkit.getPlayer(event.getUniqueId());
        if (player != null) {
            display.apply(player);
        } else {
            display.refreshNametags();
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        String prefix = display.chatPrefix(player);
        String message = event.getMessage().replace("%", "%%");
        event.setFormat(prefix + player.getName() + "§7: §f" + message);
    }
}

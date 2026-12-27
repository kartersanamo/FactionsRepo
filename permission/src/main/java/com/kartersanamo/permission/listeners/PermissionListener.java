package com.kartersanamo.permission.listeners;

import com.kartersanamo.permission.PermissionManager;
import com.kartersanamo.rank.event.PlayerRankChangeEvent;
import com.kartersanamo.rank.event.RankReloadEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.server.PluginEnableEvent;

public final class PermissionListener implements Listener {

    private final PermissionManager permissionManager;

    public PermissionListener(PermissionManager permissionManager) {
        this.permissionManager = permissionManager;
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onJoin(PlayerJoinEvent event) {
        permissionManager.apply(event.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        permissionManager.remove(event.getPlayer());
    }

    @EventHandler
    public void onRankChange(PlayerRankChangeEvent event) {
        permissionManager.refresh(event.getUniqueId());
    }

    @EventHandler
    public void onRankReload(RankReloadEvent event) {
        permissionManager.reload();
    }

    @EventHandler
    public void onPluginEnable(PluginEnableEvent event) {
        permissionManager.refreshAll();
    }
}

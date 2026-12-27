package com.kartersanamo.scoreboard;

import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class ScoreboardPlugin extends JavaPlugin {

    private static ScoreboardPlugin plugin;

    public static ScoreboardPlugin getInstance() {
        return plugin;
    }

    @Override
    public void onEnable() {
        plugin = this;
        if (getServer().getPluginManager().isPluginEnabled("Hub")) {
            getLogger().info("Hub is enabled. Scoreboard will stay off so Hub can own the sidebar.");
            return;
        }

        getServer().getPluginManager().registerEvents(new ScoreboardListener(), this);
        for (Player player : getServer().getOnlinePlayers()) {
            Sidebar.show(player);
        }
        getServer().getScheduler().runTaskTimer(this, this::refresh, 20L, 20L);
        getLogger().info("Scoreboard has been enabled!");
    }

    @Override
    public void onDisable() {
        for (Player player : getServer().getOnlinePlayers()) {
            Sidebar.hide(player);
        }
        plugin = null;
        getLogger().info("Scoreboard has been disabled!");
    }

    private void refresh() {
        for (Player player : getServer().getOnlinePlayers()) {
            Sidebar.update(player);
        }
    }
}

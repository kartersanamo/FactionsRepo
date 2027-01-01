package com.kartersanamo.display;

import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class DisplayPlugin extends JavaPlugin {

    private static DisplayPlugin plugin;
    private boolean sidebarEnabled;
    private boolean tabHeaderEnabled;

    public static DisplayPlugin getInstance() {
        return plugin;
    }

    @Override
    public void onEnable() {
        plugin = this;
        boolean hub = getServer().getPluginManager().isPluginEnabled("Hub");
        sidebarEnabled = !hub;
        tabHeaderEnabled = !hub;
        if (hub) {
            getLogger().info("Hub is enabled. Display will leave the sidebar and tab header to Hub.");
        }

        getServer().getPluginManager().registerEvents(new DisplayListener(this), this);
        if (getServer().getPluginManager().isPluginEnabled("Rank")) {
            getServer().getPluginManager().registerEvents(new RankListener(), this);
        }

        for (Player player : getServer().getOnlinePlayers()) {
            apply(player);
        }
        getServer().getScheduler().runTaskTimer(this, this::refresh, 20L, 20L);
        getLogger().info("Display has been enabled!");
    }

    @Override
    public void onDisable() {
        for (Player player : getServer().getOnlinePlayers()) {
            Sidebar.hide(player);
            Nametags.clear(player);
        }
        plugin = null;
        getLogger().info("Display has been disabled!");
    }

    void apply(Player player) {
        if (player == null || !player.isOnline()) {
            return;
        }
        Nametags.apply(player);
        if (sidebarEnabled) {
            Sidebar.show(player);
        }
        if (tabHeaderEnabled) {
            TabList.update(player);
        }
        Nametags.refresh();
    }

    private void refresh() {
        for (Player player : getServer().getOnlinePlayers()) {
            Nametags.apply(player);
            if (sidebarEnabled) {
                Sidebar.update(player);
            }
            if (tabHeaderEnabled) {
                TabList.update(player);
            }
        }
        Nametags.refresh();
    }
}

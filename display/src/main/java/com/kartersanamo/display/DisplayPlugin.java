package com.kartersanamo.display;

import com.kartersanamo.display.listener.ChatListener;
import com.kartersanamo.display.listener.DisplayListener;
import com.kartersanamo.display.listener.RankListener;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class DisplayPlugin extends JavaPlugin {

    private static DisplayPlugin plugin;
    private boolean hub;

    public static DisplayPlugin getInstance() {
        return plugin;
    }

    boolean hub() {
        return hub;
    }

    @Override
    public void onEnable() {
        plugin = this;
        hub = getServer().getPluginManager().isPluginEnabled("Hub");
        if (hub) {
            getLogger().info("Hub is enabled. Display will use the hub sidebar and tab list.");
        }

        getServer().getPluginManager().registerEvents(new DisplayListener(this), this);
        getServer().getPluginManager().registerEvents(new RankListener(), this);
        getServer().getPluginManager().registerEvents(new ChatListener(), this);

        for (Player player : getServer().getOnlinePlayers()) {
            apply(player);
        }
        getServer().getScheduler().runTaskTimer(this, this::refresh, 20L, 20L);
        getLogger().info("Display has been enabled!");
    }

    @Override
    public void onDisable() {
        for (Player player : getServer().getOnlinePlayers()) {
            hide(player);
            Nametags.clear(player);
        }
        plugin = null;
        getLogger().info("Display has been disabled!");
    }

    public void apply(Player player) {
        if (player == null || !player.isOnline()) {
            return;
        }
        Nametags.apply(player);
        if (hub) {
            HubSidebar.show(player);
            TabList.updateHub(player);
        } else {
            Sidebar.show(player);
            TabList.update(player);
        }
        Nametags.refresh();
    }

    public void hide(Player player) {
        if (hub) {
            HubSidebar.hide(player);
        } else {
            Sidebar.hide(player);
        }
    }

    private void refresh() {
        for (Player player : getServer().getOnlinePlayers()) {
            Nametags.apply(player);
            if (hub) {
                HubSidebar.update(player);
                TabList.updateHub(player);
            } else {
                Sidebar.update(player);
                TabList.update(player);
            }
        }
        Nametags.refresh();
    }
}

package com.kartersanamo.hub;

import com.kartersanamo.core.config.PluginConfig;
import com.kartersanamo.core.item.CustomItems;
import com.kartersanamo.hub.item.HubItems;
import com.kartersanamo.hub.listeners.DoubleJumpListener;
import com.kartersanamo.hub.listeners.PlayerJoinListener;
import com.kartersanamo.hub.listeners.PlayerListener;
import com.kartersanamo.hub.listeners.WorldListener;
import com.kartersanamo.hub.realm.RealmCacheStore;
import com.kartersanamo.hub.realm.RealmClient;
import com.kartersanamo.hub.server.ServerStatus;
import lombok.Getter;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
public class HubPlugin extends JavaPlugin {

    private static HubPlugin plugin;
    private PluginConfig pluginConfig;

    public static HubPlugin getInstance() {
        return plugin;
    }

    public static PluginConfig config() {
        return plugin.pluginConfig;
    }

    @Override
    public void onEnable() {
        plugin = this;
        if (!getServer().getPluginManager().isPluginEnabled("Database")) {
            getLogger().severe("Database is not enabled. Disabling Hub.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        pluginConfig = new PluginConfig(this);
        if (!RealmCacheStore.setup()) {
            getLogger().severe("Could not create the hub database. Disabling Hub.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        CustomItems.register(this, HubItems.class);
        getServer().getPluginManager().registerEvents(new PlayerJoinListener(), this);
        getServer().getPluginManager().registerEvents(new PlayerListener(), this);
        getServer().getPluginManager().registerEvents(new WorldListener(), this);
        getServer().getPluginManager().registerEvents(new DoubleJumpListener(), this);

        getServer().getWorlds().forEach(this::correctWeather);
        RealmClient.start(this);
        ServerStatus.start(this);
        getServer().getScheduler().runTaskTimer(this, this::refreshScoreboards, 40L, 40L);

        getLogger().info("Hub has been enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("Hub has been disabled!");
    }

    public void correctWeather(World world) {
        world.setStorm(false);
        world.setThundering(false);
        world.setGameRuleValue("doDaylightCycle", "false");
        world.setTime(0L);
    }

    private void refreshScoreboards() {
        for (Player player : getServer().getOnlinePlayers()) {
            HubScoreboard.updateScoreboard(player);
            HubTab.update(player);
        }
    }
}

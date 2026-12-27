package com.kartersanamo.database;

import com.kartersanamo.core.config.PluginConfig;
import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
public class DatabasePlugin extends JavaPlugin {

    private static DatabasePlugin plugin;
    private PluginConfig pluginConfig;
    private DatabaseManager manager;

    public static DatabasePlugin getInstance() {
        return plugin;
    }

    public static PluginConfig config() {
        return plugin.pluginConfig;
    }

    @Override
    public void onEnable() {
        plugin = this;
        pluginConfig = new PluginConfig(this);
        manager = new DatabaseManager(this);

        if (!manager.connect()) {
            getLogger().severe("Could not connect to MySQL. Check plugins/Database/config.yml.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        getLogger().info("DatabasePlugin has been enabled!");
    }

    @Override
    public void onDisable() {
        if (manager != null) {
            manager.close();
        }
        getLogger().info("DatabasePlugin has been disabled!");
    }
}

package com.kartersanamo.economy;

import co.aikar.commands.BukkitCommandManager;
import com.kartersanamo.core.config.PluginConfig;
import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
public class EconomyPlugin extends JavaPlugin implements Listener {

    private static EconomyPlugin plugin;
    private PluginConfig pluginConfig;
    private EconomyStore store;

    public static EconomyPlugin getInstance() {
        return plugin;
    }

    public static PluginConfig config() {
        return plugin.pluginConfig;
    }

    @Override
    public void onEnable() {
        plugin = this;
        if (!getServer().getPluginManager().isPluginEnabled("Database")) {
            getLogger().severe("Database is not enabled. Disabling Economy.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        pluginConfig = new PluginConfig(this);
        store = new EconomyStore();
        if (!store.setup()) {
            getLogger().severe("Could not create the economy database. Disabling Economy.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        getServer().getPluginManager().registerEvents(this, this);
        BukkitCommandManager commandManager = new BukkitCommandManager(this);
        commandManager.registerCommand(new BalanceCommand());
        commandManager.registerCommand(new PayCommand());
        commandManager.registerCommand(new EcoCommand());
        commandManager.registerCommand(new BalTopCommand());
        for (Player player : getServer().getOnlinePlayers()) {
            store.ensureAccount(player.getUniqueId(), player.getName());
        }

        getLogger().info("EconomyPlugin has been enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("EconomyPlugin has been disabled!");
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        store.ensureAccount(player.getUniqueId(), player.getName());
    }
}

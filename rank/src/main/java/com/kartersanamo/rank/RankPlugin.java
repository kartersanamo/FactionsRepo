package com.kartersanamo.rank;

import co.aikar.commands.BukkitCommandManager;
import com.kartersanamo.core.config.PluginConfig;
import com.kartersanamo.rank.commands.RankCommand;
import com.kartersanamo.rank.commands.RankPluginCommand;
import com.kartersanamo.rank.commands.RanksCommand;
import com.kartersanamo.rank.commands.SetRankCommand;
import com.kartersanamo.rank.event.RankReloadEvent;
import com.kartersanamo.rank.listeners.RankPlayerListener;
import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.UUID;

@Getter
public class RankPlugin extends JavaPlugin {

    private static RankPlugin plugin;
    private PluginConfig pluginConfig;
    private RankManager rankManager;

    public static RankPlugin getInstance() {
        return plugin;
    }

    public static PluginConfig config() {
        return plugin.pluginConfig;
    }

    /**
     * Instance lookup used by other plugins through reflection.
     */
    public String getRank(UUID uuid) {
        return RankAPI.getRank(uuid);
    }

    public String getRank(String name) {
        return RankAPI.getRank(name);
    }

    public String getPrimaryGroup(UUID uuid) {
        return RankAPI.getRank(uuid);
    }

    @Override
    public void onEnable() {
        plugin = this;
        if (!getServer().getPluginManager().isPluginEnabled("Database")) {
            getLogger().severe("Database is not enabled. Disabling Rank.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        pluginConfig = new PluginConfig(this);
        rankManager = new RankManager(this);
        if (!rankManager.setup()) {
            getLogger().severe("Could not create the rank database or load ranks. Disabling Rank.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        getServer().getPluginManager().registerEvents(new RankPlayerListener(rankManager), this);
        registerCommands();

        for (Player player : getServer().getOnlinePlayers()) {
            rankManager.load(player);
        }

        getLogger().info("RankPlugin has been enabled!");
    }

    @Override
    public void onDisable() {
        if (rankManager != null) {
            for (Player player : getServer().getOnlinePlayers()) {
                rankManager.unload(player.getUniqueId());
            }
        }
        getLogger().info("RankPlugin has been disabled!");
    }

    public void reloadPlugin() {
        pluginConfig.reload();
        rankManager.reloadRanks();
        for (Player player : getServer().getOnlinePlayers()) {
            rankManager.load(player);
        }
        getServer().getPluginManager().callEvent(new RankReloadEvent());
    }

    private void registerCommands() {
        BukkitCommandManager commandManager = new BukkitCommandManager(this);
        commandManager.getCommandCompletions().registerCompletion("ranks", context -> RankAPI.rankIds());
        commandManager.registerCommand(new RankCommand());
        commandManager.registerCommand(new RanksCommand());
        commandManager.registerCommand(new SetRankCommand());
        commandManager.registerCommand(new RankPluginCommand(this));
    }
}

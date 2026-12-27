package com.kartersanamo.rank;

import co.aikar.commands.BukkitCommandManager;
import com.kartersanamo.core.config.PluginConfig;
import com.kartersanamo.rank.commands.*;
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
    private RankDisplay display;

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

    public String getDisplayName(UUID uuid) {
        return RankAPI.getDisplayName(uuid);
    }

    private void migrateLegacyConfig() {
        int version = pluginConfig.getInt("config-version", 1);
        org.bukkit.configuration.ConfigurationSection ranks = pluginConfig.raw().getConfigurationSection("ranks");
        boolean legacy = ranks == null
                || ranks.contains("vip")
                || ranks.contains("mvp")
                || ranks.contains("elite")
                || !ranks.contains("sprout")
                || !ranks.contains("sequoia-plus")
                || !ranks.contains("elder")
                || !ranks.contains("owner");
        if (version >= 2 && !legacy) {
            return;
        }
        saveResource("config.yml", true);
        pluginConfig.reload();
        getLogger().info("Updated Rank config to the current rank ladder.");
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
        migrateLegacyConfig();
        rankManager = new RankManager(this);
        if (!rankManager.setup()) {
            getLogger().severe("Could not create the rank database or load ranks. Disabling Rank.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        display = new RankDisplay(rankManager);

        getServer().getPluginManager().registerEvents(new RankPlayerListener(rankManager, display), this);
        registerCommands();

        for (Player player : getServer().getOnlinePlayers()) {
            rankManager.load(player);
            display.apply(player);
        }
        getServer().getScheduler().runTaskTimer(this, display::refreshNametags, 20L, 20L);

        getLogger().info("RankPlugin has been enabled with " + RankAPI.getRanks().size() + " ranks.");
    }

    @Override
    public void onDisable() {
        if (rankManager != null) {
            for (Player player : getServer().getOnlinePlayers()) {
                if (display != null) {
                    display.clear(player);
                }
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
            display.apply(player);
        }
        getServer().getPluginManager().callEvent(new RankReloadEvent());
    }

    private void registerCommands() {
        BukkitCommandManager commandManager = new BukkitCommandManager(this);
        commandManager.getCommandCompletions().registerCompletion("ranks", context -> RankAPI.rankIds());
        commandManager.registerCommand(new RankCommand());
        commandManager.registerCommand(new RanksCommand());
        commandManager.registerCommand(new SetRankCommand());
        commandManager.registerCommand(new PromoteRankCommand());
        commandManager.registerCommand(new DemoteRankCommand());
        commandManager.registerCommand(new RankPluginCommand(this));
    }
}

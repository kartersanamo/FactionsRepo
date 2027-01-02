package com.kartersanamo.permission;

import co.aikar.commands.BukkitCommandManager;
import com.kartersanamo.core.config.PluginConfig;
import com.kartersanamo.core.managers.ChatInputManager;
import com.kartersanamo.permission.commands.PermManagerCommand;
import com.kartersanamo.permission.commands.PermissionCommand;
import com.kartersanamo.permission.listeners.PermissionListener;
import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
public class PermissionPlugin extends JavaPlugin {

    private static PermissionPlugin plugin;
    private PluginConfig pluginConfig;
    private PermissionManager permissionManager;
    private PermissibleInjector injector;
    private ChatInputManager chatInputManager;

    public static PermissionPlugin getInstance() {
        return plugin;
    }

    public static PluginConfig config() {
        return plugin.pluginConfig;
    }

    @Override
    public void onEnable() {
        plugin = this;
        if (!getServer().getPluginManager().isPluginEnabled("Database")
                || !getServer().getPluginManager().isPluginEnabled("Rank")) {
            getLogger().severe("Database and Rank must be enabled. Disabling Permission.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        pluginConfig = new PluginConfig(this);
        permissionManager = new PermissionManager(this);
        if (!permissionManager.setup()) {
            getLogger().severe("Could not create the permission database. Disabling Permission.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        injector = new PermissibleInjector(this, permissionManager);
        permissionManager.bindInjector(injector);

        chatInputManager = new ChatInputManager(this);
        getServer().getPluginManager().registerEvents(new PermissionListener(permissionManager), this);
        registerCommands();

        for (Player player : getServer().getOnlinePlayers()) {
            permissionManager.apply(player);
        }

        getLogger().info("PermissionPlugin has been enabled!");
    }

    @Override
    public void onDisable() {
        if (injector != null) {
            injector.uninjectAll();
        }
        getLogger().info("PermissionPlugin has been disabled!");
    }

    public void reloadPlugin() {
        pluginConfig.reload();
        com.kartersanamo.rank.RankPlugin rankPlugin = com.kartersanamo.rank.RankPlugin.getInstance();
        if (rankPlugin != null) {
            rankPlugin.reloadPlugin();
        }
        permissionManager.reload();
    }

    private void registerCommands() {
        BukkitCommandManager commandManager = new BukkitCommandManager(this);
        commandManager.getCommandCompletions().registerCompletion("ranks", context ->
                com.kartersanamo.rank.RankAPI.rankIds()
        );
        commandManager.getCommandCompletions().registerCompletion("permissions", context ->
                permissionManager.suggestedNodes()
        );
        commandManager.registerCommand(new PermissionCommand(this, permissionManager));
        commandManager.registerCommand(new PermManagerCommand());
    }
}

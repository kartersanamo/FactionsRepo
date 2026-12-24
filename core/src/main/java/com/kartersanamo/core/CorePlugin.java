package com.kartersanamo.core;

import co.aikar.commands.BukkitCommandManager;
import com.kartersanamo.core.commands.FeedCommand;
import com.kartersanamo.core.commands.FlyCommand;
import com.kartersanamo.core.commands.HealCommand;
import com.kartersanamo.core.commands.TeleportPositionCommand;
import com.kartersanamo.core.item.CustomItems;
import com.kartersanamo.core.menu.MenuManager;
import com.kartersanamo.core.util.BungeeUtil;
import lombok.Getter;
import org.bukkit.World;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
public class CorePlugin extends JavaPlugin {

    @Getter
    public static CorePlugin instance;
    private MenuManager menuManager;

    @Override
    public void onEnable() {
        instance = this;
        this.menuManager = MenuManager.getInstance(this);
        CustomItems.install(this);
        BungeeUtil.register(this);

        BukkitCommandManager commandManager = new BukkitCommandManager(this);
        commandManager.registerCommand(new FeedCommand());
        commandManager.registerCommand(new HealCommand());
        commandManager.registerCommand(new FlyCommand());
        commandManager.registerCommand(new TeleportPositionCommand());
        commandManager.getCommandCompletions().registerCompletion("worlds", _ ->
                getServer().getWorlds().stream()
                        .map(World::getName)
                        .toList()
        );

        getLogger().info("CorePlugin has been enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("CorePlugin has been disabled!");
        // Cleanup resources here
    }
}

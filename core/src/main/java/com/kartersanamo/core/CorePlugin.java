package com.kartersanamo.core;

import co.aikar.commands.BukkitCommandManager;
import com.kartersanamo.core.commands.FeedCommand;
import com.kartersanamo.core.commands.FlyCommand;
import com.kartersanamo.core.commands.HealCommand;
import com.kartersanamo.core.commands.TeleportPositionCommand;
import com.kartersanamo.core.commands.gamemode.*;
import com.kartersanamo.core.item.CustomItems;
import com.kartersanamo.core.menu.MenuManager;
import com.kartersanamo.core.util.BungeeUtil;
import com.kartersanamo.core.util.TimeUtil;
import lombok.Getter;
import org.bukkit.GameMode;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;

@Getter
public class CorePlugin extends JavaPlugin {

    @Getter
    public static CorePlugin instance;
    private MenuManager menuManager;

    static {
        TimeUtil.applyDefault();
    }

    @Override
    public void onLoad() {
        TimeUtil.applyDefault();
    }

    @Override
    public void onEnable() {
        instance = this;
        TimeUtil.applyDefault();
        this.menuManager = MenuManager.getInstance(this);
        CustomItems.install(this);
        BungeeUtil.register(this);
        getServer().getScheduler().runTaskTimer(this, BungeeUtil::refreshPlayerCounts, 40L, 40L);
        registerCommands();

        getLogger().info("CorePlugin has been enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("CorePlugin has been disabled!");
        // Cleanup resources here
    }

    private void registerCommands() {
        BukkitCommandManager commandManager = new BukkitCommandManager(this);
        commandManager.registerCommand(new FeedCommand());
        commandManager.registerCommand(new HealCommand());
        commandManager.registerCommand(new FlyCommand());
        commandManager.registerCommand(new TeleportPositionCommand());
        commandManager.registerCommand(new GamemodeCommand());
        commandManager.registerCommand(new GamemodeAdventureCommand());
        commandManager.registerCommand(new GamemodeCreativeCommand());
        commandManager.registerCommand(new GamemodeSpectatorCommand());
        commandManager.registerCommand(new GamemodeSurvivalCommand());
        commandManager.getCommandCompletions().registerCompletion("gamemodes", _ ->
                Arrays.stream(GameMode.values())
                        .map(mode -> mode.name().toLowerCase())
                        .toList()
        );
    }
}

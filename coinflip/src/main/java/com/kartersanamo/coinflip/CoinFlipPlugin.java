package com.kartersanamo.coinflip;

import co.aikar.commands.BukkitCommandManager;
import com.kartersanamo.core.util.ColorUtil;
import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;

public class CoinFlipPlugin extends JavaPlugin {
    private final static String PREFIX = ColorUtil.translate("&a&lCoinflip &8» &7");
    private static CoinFlipPlugin plugin;
    @Getter
    private final CoinFlipManager coinFlipManager;
    @Getter
    private final CoinFlipStatsStore statsStore;

    public CoinFlipPlugin() {
        this.coinFlipManager = new CoinFlipManager();
        this.statsStore = new CoinFlipStatsStore();
    }

    public static CoinFlipPlugin getInstance() {
        return plugin;
    }

    public static String prefix(String message, Object... args) {
        return PREFIX + String.format(ColorUtil.translate(message), args);
    }

    @Override
    public void onEnable() {
        plugin = this;
        if (!getServer().getPluginManager().isPluginEnabled("Database")) {
            getLogger().severe("Database is not enabled. Disabling CoinFlip.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        if (!statsStore.setup()) {
            getLogger().severe("Could not create the coinflip database. Disabling CoinFlip.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        BukkitCommandManager commandManager = new BukkitCommandManager(this);
        commandManager.registerCommand(new CoinFlipCommand(this.coinFlipManager));
    }

    @Override
    public void onDisable() {
        // cleanup on disable
    }
}

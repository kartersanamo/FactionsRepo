package com.kartersanamo.coinflip;

import co.aikar.commands.BukkitCommandManager;
import com.kartersanamo.core.util.ColorUtil;
import org.bukkit.plugin.java.JavaPlugin;

public class CoinFlipPlugin extends JavaPlugin {
    private final static String PREFIX = ColorUtil.translate("&a&lCoinflip &8» &7");
    private final CoinFlipManager coinFlipManager;

    public CoinFlipPlugin() {
        this.coinFlipManager = new CoinFlipManager();
    }

    public static String prefix(String message, Object... args) {
        return PREFIX + String.format(ColorUtil.translate(message), args);
    }

    @Override
    public void onEnable() {
        BukkitCommandManager commandManager = new BukkitCommandManager(this);
        commandManager.registerCommand(new CoinFlipCommand(this.coinFlipManager));
    }

    @Override
    public void onDisable() {
        // cleanup on disable
    }
}

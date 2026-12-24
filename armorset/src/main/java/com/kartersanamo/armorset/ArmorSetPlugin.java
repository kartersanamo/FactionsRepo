package com.kartersanamo.armorset;

import co.aikar.commands.BukkitCommandManager;
import com.kartersanamo.armorset.sets.MinerSet;
import com.kartersanamo.armorset.sets.SpeedsterSet;
import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;

public class ArmorSetPlugin extends JavaPlugin {

    @Getter
    private static ArmorSetPlugin plugin;
    @Getter
    public ArmorSetManager armorSetManager;

    public ArmorSetPlugin() {
        plugin = this;
    }

    @Override
    public void onEnable() {
        armorSetManager = new ArmorSetManager();
        armorSetManager.register(new SpeedsterSet());
        armorSetManager.register(new MinerSet());

        BukkitCommandManager commandManager = new BukkitCommandManager(this);
        commandManager.registerCommand(new ArmorSetCommand());
    }

    @Override
    public void onDisable() {
        // plugin cleanup stuff here
    }
}

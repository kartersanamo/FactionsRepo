package com.kartersanamo.armorset;

import co.aikar.commands.BukkitCommandManager;
import com.kartersanamo.armorset.sets.MinerSet;
import com.kartersanamo.armorset.sets.SpeedsterSet;
import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.stream.Collectors;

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

        getServer().getPluginManager().registerEvents(new ArmorSetListener(armorSetManager), this);
        armorSetManager.refreshAll();

        BukkitCommandManager commandManager = new BukkitCommandManager(this);
        commandManager.registerCommand(new ArmorSetCommand());
        commandManager.getCommandCompletions().registerCompletion("armorsets", _ ->
                armorSetManager.getAll().stream()
                        .map(set -> set.id)
                        .collect(Collectors.toList())
        );
    }

    @Override
    public void onDisable() {
        if (armorSetManager != null) {
            armorSetManager.unequipAll();
        }
    }
}

package com.kartersanamo.enchant;

import co.aikar.commands.BukkitCommandManager;
import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
public class EnchantPlugin extends JavaPlugin {
    @Getter
    private static EnchantPlugin plugin;
    public EnchantManager enchantManager;

    public EnchantPlugin() {
        plugin = this;
    }

    @Override
    public void onEnable() {
        enchantManager = new EnchantManager();
        for (EnchantType enchantType : EnchantType.values()) {
            enchantManager.register(enchantType.enchant());
        }

        getServer().getPluginManager().registerEvents(new EnchantListener(enchantManager), this);
        enchantManager.refreshAll();

        BukkitCommandManager commandManager = new BukkitCommandManager(this);
        commandManager.registerCommand(new EnchantCommand(enchantManager));
        commandManager.getCommandCompletions().registerCompletion("enchant", _ ->
                enchantManager.getAll().stream()
                        .map(enchant -> enchant.id)
                        .toList()
        );
    }

    @Override
    public void onDisable() {
        if (enchantManager != null) {
            enchantManager.unequipAll();
        }
    }
}

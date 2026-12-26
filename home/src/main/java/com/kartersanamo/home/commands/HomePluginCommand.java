package com.kartersanamo.home.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import com.kartersanamo.home.HomeMessages;
import com.kartersanamo.home.HomePlugin;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@CommandAlias("homeplugin")
public class HomePluginCommand extends BaseCommand {

    private final HomePlugin plugin;

    public HomePluginCommand(HomePlugin plugin) {
        this.plugin = plugin;
    }

    @Default
    public void onDefault(CommandSender sender) {
        HomeMessages.info(sender, "Usage: /homeplugin <reload|admin>");
    }

    @Subcommand("reload")
    @CommandPermission("home.reload")
    public void onReload(CommandSender sender) {
        plugin.reloadPlugin();
        HomeMessages.success(sender, "Config reloaded.");
    }

    @Subcommand("admin|manage")
    @CommandPermission("home.admin")
    @Syntax("[player]")
    public void onAdmin(Player player, @Optional String targetName) {
        AdminHomesCommand.openTargetHomes(player, plugin.getHomeManager(), targetName);
    }
}

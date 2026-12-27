package com.kartersanamo.rank.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Subcommand;
import com.kartersanamo.rank.RankMessages;
import com.kartersanamo.rank.RankPlugin;
import org.bukkit.command.CommandSender;

@CommandAlias("rankplugin")
public final class RankPluginCommand extends BaseCommand {

    private final RankPlugin plugin;

    public RankPluginCommand(RankPlugin plugin) {
        this.plugin = plugin;
    }

    @Default
    public void onDefault(CommandSender sender) {
        RankMessages.info(sender, "Usage: /rankplugin reload");
    }

    @Subcommand("reload")
    @CommandPermission("rank.admin")
    public void onReload(CommandSender sender) {
        plugin.reloadPlugin();
        RankMessages.success(sender, "Rank config reloaded.");
    }
}

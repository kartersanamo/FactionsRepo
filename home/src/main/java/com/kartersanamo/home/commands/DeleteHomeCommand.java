package com.kartersanamo.home.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Syntax;
import com.kartersanamo.home.HomeMessages;
import com.kartersanamo.home.HomePlugin;
import com.kartersanamo.home.managers.HomeManager;
import org.bukkit.entity.Player;

@CommandAlias("deletehome|delhome")
public class DeleteHomeCommand extends BaseCommand {

    private final HomeManager homeManager;

    public DeleteHomeCommand(HomeManager homeManager) {
        this.homeManager = homeManager;
    }

    @Default
    @Syntax("<name>")
    @CommandCompletion("@homes")
    public void onDeleteHome(Player player, String homeName) {
        if (!homeManager.exists(player.getUniqueId(), homeName)) {
            HomeMessages.error(player, "You do not have a home by the name of " + homeName);
            return;
        }
        homeManager.deleteHome(player.getUniqueId(), homeName);
        HomeMessages.info(player, "Your home " + homeName + " has been deleted");
        HomePlugin.config().playEffect(player, "effects.delete-home");
    }
}

package com.kartersanamo.home.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Syntax;
import com.kartersanamo.home.HomeMessages;
import com.kartersanamo.home.HomePlugin;
import com.kartersanamo.home.managers.HomeManager;
import com.kartersanamo.home.models.Home;
import org.bukkit.entity.Player;

@CommandAlias("renamehome")
public class RenameHomeCommand extends BaseCommand {

    private final HomeManager homeManager;

    public RenameHomeCommand(HomeManager homeManager) {
        this.homeManager = homeManager;
    }

    @Default
    @Syntax("<name> <new_name>")
    @CommandCompletion("@homes")
    public void onRenameHome(Player player, String homeName, String newName) {
        Home home = homeManager.getHome(player.getUniqueId(), homeName);
        if (home == null) {
            HomeMessages.error(player, "You do not have a home by the name of " + homeName);
            return;
        }
        if (homeManager.homeNameHasColor(newName)) {
            HomeMessages.error(player, "Home names cannot contain color codes");
            return;
        }
        if (homeManager.exists(player.getUniqueId(), newName)) {
            HomeMessages.error(player, "A home with this name already exists");
            return;
        }
        if (homeManager.isHomeNameCorrectSize(newName)) {
            HomeMessages.error(
                    player,
                    "Please enter a home name between "
                            + HomePlugin.config().getInt("home.name.min-length", 3)
                            + " and "
                            + HomePlugin.config().getInt("home.name.max-length", 16)
                            + " characters"
            );
            return;
        }

        home.setDisplayName(newName);
        homeManager.update(home);
        HomeMessages.info(player, "Successfully changed your home's name (" + homeName + " -> " + newName + ")");
        HomePlugin.config().playEffect(player, "effects.rename-home");
    }
}

package com.kartersanamo.home.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Syntax;
import com.kartersanamo.home.HomeMessages;
import com.kartersanamo.home.managers.HomeManager;
import com.kartersanamo.home.models.Home;
import org.bukkit.entity.Player;

@CommandAlias("home")
public class HomeCommand extends BaseCommand {

    private final HomeManager homeManager;

    public HomeCommand(HomeManager homeManager) {
        this.homeManager = homeManager;
    }

    @Default
    @Syntax("<name>")
    @CommandCompletion("@homes")
    public void onHome(Player player, String name) {
        if (homeManager.homeNameHasColor(name)) {
            HomeMessages.error(player, "Home names cannot contain color codes");
            return;
        }
        if (!homeManager.exists(player.getUniqueId(), name)) {
            HomeMessages.error(player, "You do not have a home by the name of " + name);
            return;
        }

        Home home = homeManager.getHome(player.getUniqueId(), name);
        if (home == null) {
            HomeMessages.error(player, "I failed to get the home by the name of " + name);
            return;
        }
        home.teleport();
        homeManager.update(home);
    }
}

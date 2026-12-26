package com.kartersanamo.home.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Syntax;
import com.kartersanamo.home.HomeMessages;
import com.kartersanamo.home.managers.HomeManager;
import com.kartersanamo.home.menus.ManageHomesMenu;
import com.kartersanamo.home.models.Home;
import org.bukkit.entity.Player;

@CommandAlias("edithome")
public class EditHomeCommand extends BaseCommand {

    private final HomeManager homeManager;

    public EditHomeCommand(HomeManager homeManager) {
        this.homeManager = homeManager;
    }

    @Default
    @Syntax("<name>")
    @CommandCompletion("@homes")
    public void onEditHome(Player player, String homeName) {
        if (!homeManager.exists(player.getUniqueId(), homeName)) {
            HomeMessages.error(player, "You do not have a home by the name of " + homeName);
            return;
        }

        Home home = homeManager.getHome(player.getUniqueId(), homeName);
        if (home == null) {
            HomeMessages.error(player, "Home result is null");
            return;
        }
        new ManageHomesMenu(homeManager, home, player).open(player);
    }
}

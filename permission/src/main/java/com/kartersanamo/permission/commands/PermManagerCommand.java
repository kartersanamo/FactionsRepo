package com.kartersanamo.permission.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import com.kartersanamo.permission.PermissionMessages;
import com.kartersanamo.permission.menu.PermManagerMenu;
import com.kartersanamo.rank.RankAPI;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@CommandAlias("permmanager|pmanager|permgui")
public final class PermManagerCommand extends BaseCommand {

    static boolean canOpen(Player player) {
        if (player.hasPermission("permission.admin")) {
            return true;
        }
        return "owner".equalsIgnoreCase(RankAPI.getRank(player.getUniqueId()));
    }

    @Default
    public void onOpen(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            PermissionMessages.error(sender, "Only players can open the permission manager.");
            return;
        }
        if (!canOpen(player)) {
            PermissionMessages.error(player, "You do not have permission to open the permission manager.");
            return;
        }
        PermManagerMenu.show(player);
    }
}

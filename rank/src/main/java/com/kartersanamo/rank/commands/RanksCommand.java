package com.kartersanamo.rank.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Subcommand;
import com.kartersanamo.rank.Rank;
import com.kartersanamo.rank.RankAPI;
import com.kartersanamo.rank.RankMessages;
import com.kartersanamo.rank.menu.RanksMenu;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@CommandAlias("ranks")
@CommandPermission("rank.commands.rank")
public final class RanksCommand extends BaseCommand {

    private static void list(CommandSender sender) {
        RankMessages.info(sender, "Ranks:");
        for (Rank rank : RankAPI.getRanks()) {
            String inherit = rank.inherit() == null ? "none" : rank.inherit();
            sender.sendMessage(RankMessages.color(
                    "&8- " + rank.color() + rank.displayName()
                            + " &7(" + rank.id() + ", " + rank.group()
                            + ", inherit " + inherit + ")"
            ));
        }
    }

    @Default
    public void onRanks(CommandSender sender) {
        if (sender instanceof Player player) {
            new RanksMenu(player).open(player);
            return;
        }
        list(sender);
    }

    @Subcommand("list")
    public void onList(CommandSender sender) {
        list(sender);
    }
}

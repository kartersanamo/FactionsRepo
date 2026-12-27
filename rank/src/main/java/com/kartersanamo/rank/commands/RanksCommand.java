package com.kartersanamo.rank.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import com.kartersanamo.rank.Rank;
import com.kartersanamo.rank.RankAPI;
import com.kartersanamo.rank.RankMessages;
import org.bukkit.command.CommandSender;

@CommandAlias("ranks")
@CommandPermission("rank.commands.rank")
public final class RanksCommand extends BaseCommand {

    @Default
    public void onRanks(CommandSender sender) {
        RankMessages.info(sender, "Ranks:");
        for (Rank rank : RankAPI.getRanks()) {
            String inherit = rank.inherit() == null ? "none" : rank.inherit();
            sender.sendMessage(RankMessages.color(
                    "&8- " + rank.color() + rank.displayName()
                            + " &7(" + rank.id() + ", weight " + rank.weight()
                            + ", inherit " + inherit + ")"
            ));
        }
    }
}

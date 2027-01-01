package com.kartersanamo.rank.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import com.kartersanamo.rank.Rank;
import com.kartersanamo.rank.RankAPI;
import com.kartersanamo.rank.RankMessages;
import org.bukkit.command.CommandSender;

import java.util.UUID;

@CommandAlias("demoterank|rankdemote")
@CommandPermission("rank.admin")
public final class DemoteRankCommand extends BaseCommand {

    @Default
    @Syntax("<player>")
    @CommandCompletion("@players")
    public void onDemote(CommandSender sender, String targetName) {
        UUID uuid = RankAPI.resolveUuid(targetName);
        if (uuid == null) {
            RankMessages.error(sender, "Could not find a player named '" + targetName + "'.");
            return;
        }
        Rank current = RankAPI.rankOf(uuid);
        if (current != null && current.cosmetic()) {
            RankMessages.error(sender, RankAPI.resolveName(uuid) + " has the cosmetic " + current.displayName()
                    + " rank. Use /setrank to change it.");
            return;
        }
        Rank previous = RankAPI.previousRank(RankAPI.getRank(uuid));
        if (previous == null) {
            RankMessages.error(sender, RankAPI.resolveName(uuid) + " is already the lowest rank.");
            return;
        }
        SetRankCommand.apply(sender, targetName, previous.id());
    }
}

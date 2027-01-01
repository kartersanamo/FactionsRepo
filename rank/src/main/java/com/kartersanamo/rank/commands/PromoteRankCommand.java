package com.kartersanamo.rank.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import com.kartersanamo.rank.Rank;
import com.kartersanamo.rank.RankAPI;
import com.kartersanamo.rank.RankMessages;
import org.bukkit.command.CommandSender;

import java.util.UUID;

@CommandAlias("promoterank|rankpromote")
@CommandPermission("rank.admin")
public final class PromoteRankCommand extends BaseCommand {

    @Default
    @Syntax("<player>")
    @CommandCompletion("@players")
    public void onPromote(CommandSender sender, String targetName) {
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
        Rank next = RankAPI.nextRank(RankAPI.getRank(uuid));
        if (next == null) {
            RankMessages.error(sender, RankAPI.resolveName(uuid) + " is already the highest rank.");
            return;
        }
        SetRankCommand.apply(sender, targetName, next.id());
    }
}

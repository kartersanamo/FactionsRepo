package com.kartersanamo.rank.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import com.kartersanamo.rank.Rank;
import com.kartersanamo.rank.RankAPI;
import com.kartersanamo.rank.RankMessages;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.UUID;

@CommandAlias("setrank")
@CommandPermission("rank.admin")
public final class SetRankCommand extends BaseCommand {

    @Default
    @Syntax("<player> <rank>")
    @CommandCompletion("@players @ranks")
    public void onSetRank(CommandSender sender, String targetName, String rankId) {
        if (!RankAPI.hasRank(rankId)) {
            RankMessages.error(sender, "Unknown rank '" + rankId + "'. Use /ranks.");
            return;
        }
        UUID uuid = RankAPI.resolveUuid(targetName);
        if (uuid == null) {
            RankMessages.error(sender, "Could not find a player named '" + targetName + "'.");
            return;
        }
        String name = RankAPI.resolveName(uuid);
        if (!RankAPI.setRank(uuid, name, rankId)) {
            RankMessages.error(sender, "Could not set " + name + "'s rank.");
            return;
        }
        Rank rank = RankAPI.getRankData(rankId);
        String display = rank == null ? rankId : rank.displayName();
        RankMessages.success(sender, "Set " + name + "'s rank to " + display + ".");
        Player target = Bukkit.getPlayer(uuid);
        if (target != null && target != sender) {
            RankMessages.info(target, "Your rank is now " + display + ".");
        }
    }
}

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

@CommandAlias("setrank|rankset")
@CommandPermission("rank.admin")
public final class SetRankCommand extends BaseCommand {

    static void apply(CommandSender sender, String targetName, String rankInput) {
        String rankId = RankAPI.resolveId(rankInput);
        if (rankId == null) {
            RankMessages.error(sender, "Unknown rank '" + rankInput + "'. Use /ranks list.");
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

    @Default
    @Syntax("<player> <rank>")
    @CommandCompletion("@players @ranks")
    public void onSetRank(CommandSender sender, String targetName, String rankId) {
        apply(sender, targetName, rankId);
    }
}

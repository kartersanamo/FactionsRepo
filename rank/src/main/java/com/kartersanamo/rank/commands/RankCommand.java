package com.kartersanamo.rank.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import com.kartersanamo.rank.Rank;
import com.kartersanamo.rank.RankAPI;
import com.kartersanamo.rank.RankMessages;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.UUID;

@CommandAlias("rank")
@CommandPermission("rank.commands.rank")
public final class RankCommand extends BaseCommand {

    @Default
    @Syntax("[player]")
    @CommandCompletion("@players")
    public void onRank(CommandSender sender, @Optional String targetName) {
        UUID uuid;
        String name;
        if (targetName == null || targetName.isBlank()) {
            if (!(sender instanceof Player player)) {
                RankMessages.error(sender, "Usage: /rank <player>");
                return;
            }
            uuid = player.getUniqueId();
            name = player.getName();
        } else {
            uuid = RankAPI.resolveUuid(targetName);
            if (uuid == null) {
                RankMessages.error(sender, "Could not find a player named '" + targetName + "'.");
                return;
            }
            name = RankAPI.resolveName(uuid);
        }

        Rank rank = RankAPI.getRankData(RankAPI.getRank(uuid));
        String display = rank == null ? RankAPI.getRank(uuid) : rank.displayName();
        RankMessages.info(sender, name + " is " + display + ".");
    }
}

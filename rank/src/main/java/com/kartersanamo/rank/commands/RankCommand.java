package com.kartersanamo.rank.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import com.kartersanamo.rank.Rank;
import com.kartersanamo.rank.RankAPI;
import com.kartersanamo.rank.RankMessages;
import com.kartersanamo.rank.menu.RanksMenu;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.UUID;

@CommandAlias("rank")
@CommandPermission("rank.commands.rank")
public final class RankCommand extends BaseCommand {

    private static void show(CommandSender sender, String targetName) {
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

        Rank rank = RankAPI.rankOf(uuid);
        String display = rank == null ? RankAPI.getRank(uuid) : rank.displayName();
        RankMessages.info(sender, name + " is " + display + ".");
        if (rank != null) {
            sender.sendMessage(RankMessages.color("&7ID: &f" + rank.id() + " &8| &7Group: &f" + rank.group()));
        }
    }

    @Default
    @Syntax("[player]")
    @CommandCompletion("@players")
    public void onRank(CommandSender sender, @Optional String targetName) {
        if ((targetName == null || targetName.isBlank()) && sender instanceof Player player) {
            new RanksMenu(player).open(player);
            return;
        }
        show(sender, targetName);
    }

    @Subcommand("info|show")
    @Syntax("[player]")
    @CommandCompletion("@players")
    public void onInfo(CommandSender sender, @Optional String targetName) {
        show(sender, targetName);
    }
}

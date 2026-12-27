package com.kartersanamo.coinflip;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import com.kartersanamo.core.menu.LogMenu;
import com.kartersanamo.core.util.StringUtil;
import com.kartersanamo.core.util.TimeUtil;
import com.kartersanamo.economy.AmountParser;
import com.kartersanamo.economy.Economy;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@CommandAlias("coinflip|cf")
@CommandPermission("coinflip.commands.coinflip")
public class CoinFlipCommand extends BaseCommand {
    private final CoinFlipManager coinFlipManager;

    public CoinFlipCommand(CoinFlipManager coinFlipManager) {
        this.coinFlipManager = coinFlipManager;
    }

    @Default
    @Syntax("<amount>")
    public void onCoinFlip(Player player, @Optional String amountStr) {
        if (amountStr == null) {
            QueueMenu menu = new QueueMenu(coinFlipManager);
            menu.open(player);
            return;
        }

        long parsed = AmountParser.parse(amountStr);
        if (parsed <= 0L || parsed > Integer.MAX_VALUE) {
            player.sendMessage(CoinFlipPlugin.prefix("Failed! '&c%s&7' is not a valid wager, please try again!", amountStr));
            return;
        }
        int amount = (int) parsed;

        if (amount < coinFlipManager.MINIMUM_WAGER) {
            player.sendMessage(CoinFlipPlugin.prefix("That amount is less than the minimum wager of &c%s&7, please try again!",
                    Economy.format(coinFlipManager.MINIMUM_WAGER)));
            return;
        }

        if (!(Economy.has(player, amount))) {
            player.sendMessage(CoinFlipPlugin.prefix("You do not have enough money to create this wager!"));
            return;
        }

        if (coinFlipManager.hasPending(player.getUniqueId())) {
            player.sendMessage(CoinFlipPlugin.prefix("You already have a pending coin flip. Run '&c/cf cancel&7' first!"));
            return;
        }

        ChooseSideMenu menu = new ChooseSideMenu(coinFlipManager, player, amount);
        menu.open(player);
    }

    @Subcommand("cancel")
    public void onCancel(Player player) {
        if (!(coinFlipManager.hasPending(player.getUniqueId()))) {
            player.sendMessage(CoinFlipPlugin.prefix("You do not have a pending coin flip request!"));
            return;
        }

        int amount = coinFlipManager.cancelCoinFlip(player);
        if (amount == -1) {
            player.sendMessage(CoinFlipPlugin.prefix("You do not have a pending coin flip request!"));
            return;
        }
        player.sendMessage(CoinFlipPlugin.prefix("You have canceled your coin flip of '&a%s&7'.", Economy.format(amount)));
    }

    @Subcommand("stats")
    @Syntax("[player]")
    public void onStats(Player player, @Optional String targetName) {
        CoinFlipStatsStore statsStore = CoinFlipPlugin.getInstance().getStatsStore();
        UUID uuid = player.getUniqueId();
        String displayName = player.getName();

        if (targetName != null && !targetName.isBlank()) {
            uuid = statsStore.resolvePlayer(targetName);
            if (uuid == null) {
                player.sendMessage(CoinFlipPlugin.prefix("Could not find a player named '&c%s&7'.", targetName));
                return;
            }
            displayName = statsStore.resolveName(uuid);
        }

        CoinFlipStats stats = statsStore.getStats(uuid);
        player.sendMessage(CoinFlipPlugin.prefix("&f%s&7's coinflip stats:", displayName));
        player.sendMessage(CoinFlipPlugin.prefix("Wins: &a%s &7Losses: &c%s &7Ratio: &f%s &7(&a%s&7:&c%s&7)",
                stats.wins(), stats.losses(), stats.formattedRatio(), stats.wins(), stats.losses()));
        player.sendMessage(CoinFlipPlugin.prefix("Won: &a%s &7Lost: &c%s",
                Economy.format(stats.wonAmount()), Economy.format(stats.lostAmount())));
    }

    private static void addMatch(LogMenu menu, CoinFlipMatch match, String playerId) {
        String when = formatTime(match.playedAt());
        String side = StringUtil.title(match.creatorSide());
        if (playerId == null) {
            menu.add(
                    Material.PAPER,
                    "&f" + match.creatorName() + " &7vs &f" + match.opponentName(),
                    "&eWager: &a" + Economy.format(match.wager()),
                    "&eWinner: &a" + match.winnerName(),
                    "&eLoser: &c" + match.loserName(),
                    "&eCreator Side: &7" + side,
                    "&ePlayed: &7" + when
            );
            return;
        }

        boolean won = match.wonBy(playerId);
        menu.add(
                won ? Material.EMERALD : Material.REDSTONE,
                (won ? "&aWon" : "&cLost") + " &7vs &f" + match.opponentNameFor(playerId),
                "&eWager: &a" + Economy.format(match.wager()),
                "&eWinner: &a" + match.winnerName(),
                "&eCreator Side: &7" + side,
                "&ePlayed: &7" + when
        );
    }

    private static String formatTime(Object value) {
        if (value instanceof Timestamp timestamp) {
            return TimeUtil.formatUnix(timestamp.getTime());
        }
        if (value instanceof Date date) {
            return TimeUtil.formatUnix(date.getTime());
        }
        if (value instanceof LocalDateTime localDateTime) {
            return TimeUtil.formatUnix(localDateTime.atZone(TimeUtil.timezone()).toInstant().toEpochMilli());
        }
        return value == null ? "Unknown" : value.toString();
    }

    @Subcommand("logs")
    @CommandPermission("coinflip.admin.logs")
    @Syntax("[ign] [won|lost]")
    @CommandCompletion("@players won|lost")
    public void onLogs(Player player, @Optional String ign, @Optional String result) {
        CoinFlipStatsStore statsStore = CoinFlipPlugin.getInstance().getStatsStore();
        UUID uuid = null;
        String displayName = null;

        if (result != null && !result.isBlank() && (ign == null || ign.isBlank())) {
            player.sendMessage(CoinFlipPlugin.prefix("Provide a player name to filter by '&c%s&7'.", result));
            return;
        }

        if (result != null && !result.isBlank()
                && !result.equalsIgnoreCase("won")
                && !result.equalsIgnoreCase("lost")) {
            player.sendMessage(CoinFlipPlugin.prefix("Filter must be '&awon&7' or '&clost&7'."));
            return;
        }

        if (ign != null && !ign.isBlank()) {
            uuid = statsStore.resolvePlayer(ign);
            if (uuid == null) {
                player.sendMessage(CoinFlipPlugin.prefix("Could not find a player named '&c%s&7'.", ign));
                return;
            }
            displayName = statsStore.resolveName(uuid);
        }

        List<CoinFlipMatch> matches = statsStore.listMatches(uuid, result);
        String title = displayName == null ? "Coinflip Logs" : displayName + "'s CF Logs";
        if (title.length() > 32) {
            title = title.substring(0, 32);
        }

        LogMenu menu = new LogMenu(title);
        String playerId = uuid == null ? null : uuid.toString();
        for (CoinFlipMatch match : matches) {
            addMatch(menu, match, playerId);
        }
        menu.open(player);
    }
}

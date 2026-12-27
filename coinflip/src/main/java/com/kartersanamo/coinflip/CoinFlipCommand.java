package com.kartersanamo.coinflip;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import com.kartersanamo.economy.Economy;
import org.bukkit.entity.Player;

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

        int amount = coinFlipManager.parseWager(amountStr);
        if (amount == -1) {
            player.sendMessage(CoinFlipPlugin.prefix("Failed! '&c%s&7' is not a valid wager, please try again!", amountStr));
            return;
        }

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
}

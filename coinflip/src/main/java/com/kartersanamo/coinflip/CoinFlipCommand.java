package com.kartersanamo.coinflip;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import com.kartersanamo.economy.Economy;
import org.bukkit.entity.Player;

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
}

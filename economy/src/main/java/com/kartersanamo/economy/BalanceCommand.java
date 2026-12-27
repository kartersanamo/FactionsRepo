package com.kartersanamo.economy;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import com.kartersanamo.core.util.ColorUtil;
import org.bukkit.entity.Player;

@CommandAlias("balance|bal")
@CommandPermission("economy.commands.balance")
public class BalanceCommand extends BaseCommand {

    @Default
    public void onBalance(Player player) {
        player.sendMessage(ColorUtil.translate(
                "&a&lEconomy &8» &7Balance: &a" + Economy.format(Economy.getBalance(player))
        ));
    }
}

package com.kartersanamo.economy;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import com.kartersanamo.core.util.ColorUtil;
import org.bukkit.entity.Player;

import java.util.UUID;

@CommandAlias("balance|bal")
@CommandPermission("economy.commands.balance")
public class BalanceCommand extends BaseCommand {

    @Default
    @Syntax("[ign]")
    @CommandCompletion("@players")
    public void onBalance(Player player, @Optional String ign) {
        if (ign == null || ign.isBlank()) {
            player.sendMessage(ColorUtil.translate(
                    "&a&lEconomy &8» &7Balance: &a" + Economy.format(Economy.getBalance(player))
            ));
            return;
        }

        EconomyStore store = EconomyPlugin.getInstance().getStore();
        UUID uuid = store.resolveUuid(ign);
        if (uuid == null) {
            player.sendMessage(ColorUtil.translate(
                    "&a&lEconomy &8» &7Could not find a player named '&c" + ign + "&7'."
            ));
            return;
        }

        String name = store.resolveName(uuid);
        player.sendMessage(ColorUtil.translate(
                "&a&lEconomy &8» &f" + name + "&7's balance: &a" + Economy.format(Economy.getBalance(uuid))
        ));
    }
}

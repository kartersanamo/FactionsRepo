package com.kartersanamo.economy;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import com.kartersanamo.core.util.ColorUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

@CommandAlias("pay")
@CommandPermission("economy.commands.pay")
public class PayCommand extends BaseCommand {

    private static long parseAmount(String amountStr) {
        if (amountStr == null || amountStr.isBlank()) {
            return -1L;
        }

        String input = amountStr.trim().toLowerCase().replace(",", "");
        double multiplier = 1D;
        if (input.endsWith("k")) {
            multiplier = 1_000D;
            input = input.substring(0, input.length() - 1);
        } else if (input.endsWith("m")) {
            multiplier = 1_000_000D;
            input = input.substring(0, input.length() - 1);
        }

        if (!input.matches("\\d+(\\.\\d+)?")) {
            return -1L;
        }

        try {
            double parsed = Double.parseDouble(input) * multiplier;
            long amount = Math.round(parsed);
            return amount > 0L ? amount : -1L;
        } catch (NumberFormatException exception) {
            return -1L;
        }
    }

    private static String prefix(String message) {
        return ColorUtil.translate("&a&lEconomy &8» &7" + message);
    }

    @Default
    @Syntax("<ign> <amount>")
    @CommandCompletion("@players")
    public void onPay(Player player, String ign, String amountStr) {
        long amount = parseAmount(amountStr);
        if (amount <= 0L) {
            player.sendMessage(prefix("Invalid amount '&c" + amountStr + "&7'."));
            return;
        }

        EconomyStore store = EconomyPlugin.getInstance().getStore();
        UUID targetId = store.resolveUuid(ign);
        if (targetId == null) {
            player.sendMessage(prefix("Could not find a player named '&c" + ign + "&7'."));
            return;
        }
        if (targetId.equals(player.getUniqueId())) {
            player.sendMessage(prefix("You cannot pay yourself."));
            return;
        }
        if (!Economy.has(player, amount)) {
            player.sendMessage(prefix("You do not have enough money to pay &a" + Economy.format(amount) + "&7."));
            return;
        }

        String targetName = store.resolveName(targetId);
        if (!Economy.pay(player, targetId, targetName, amount)) {
            player.sendMessage(prefix("Payment failed. Please try again."));
            return;
        }

        player.sendMessage(prefix("You paid &f" + targetName + " &a" + Economy.format(amount) + "&7."));
        Player target = Bukkit.getPlayer(targetId);
        if (target != null) {
            target.sendMessage(prefix("&f" + player.getName() + " &7paid you &a" + Economy.format(amount) + "&7."));
        }
    }
}

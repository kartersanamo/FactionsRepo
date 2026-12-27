package com.kartersanamo.economy;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import com.kartersanamo.core.menu.LogMenu;
import com.kartersanamo.core.util.ColorUtil;
import com.kartersanamo.core.util.StringUtil;
import com.kartersanamo.core.util.TimeUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@CommandAlias("eco|economy")
@CommandPermission("economy.admin")
public class EcoCommand extends BaseCommand {

    private static Target resolve(CommandSender sender, String ign) {
        EconomyStore store = EconomyPlugin.getInstance().getStore();
        UUID uuid = store.resolveUuid(ign);
        if (uuid == null) {
            sender.sendMessage(prefix("Could not find a player named '&c" + ign + "&7'."));
            return null;
        }
        return new Target(uuid, store.resolveName(uuid));
    }

    private static void notifyTarget(UUID uuid, String message) {
        Player target = Bukkit.getPlayer(uuid);
        if (target != null) {
            target.sendMessage(prefix(message));
        }
    }

    private static String prefix(String message) {
        return ColorUtil.translate("&a&lEconomy &8» &7" + message);
    }

    @Subcommand("set")
    @Syntax("<ign> <amount>")
    @CommandCompletion("@players")
    public void onSet(CommandSender sender, String ign, String amountStr) {
        Target target = resolve(sender, ign);
        if (target == null) {
            return;
        }

        long amount = AmountParser.parseAllowZero(amountStr);
        if (amount < 0L) {
            sender.sendMessage(prefix("Invalid amount '&c" + amountStr + "&7'."));
            return;
        }

        String reason = "eco set by " + sender.getName();
        if (!Economy.set(target.uuid, target.name, amount, reason)) {
            sender.sendMessage(prefix("Could not set &f" + target.name + "&7's balance."));
            return;
        }

        sender.sendMessage(prefix("Set &f" + target.name + "&7's balance to &a" + Economy.format(amount) + "&7."));
        notifyTarget(target.uuid, "Your balance was set to &a" + Economy.format(amount) + "&7.");
    }

    @Subcommand("add|give")
    @Syntax("<ign> <amount>")
    @CommandCompletion("@players")
    public void onAdd(CommandSender sender, String ign, String amountStr) {
        Target target = resolve(sender, ign);
        if (target == null) {
            return;
        }

        long amount = AmountParser.parse(amountStr);
        if (amount <= 0L) {
            sender.sendMessage(prefix("Invalid amount '&c" + amountStr + "&7'."));
            return;
        }

        String reason = "eco add by " + sender.getName();
        if (!Economy.add(target.uuid, target.name, amount, reason)) {
            sender.sendMessage(prefix("Could not add money to &f" + target.name + "&7."));
            return;
        }

        sender.sendMessage(prefix("Added &a" + Economy.format(amount) + " &7to &f" + target.name
                + "&7. New balance: &a" + Economy.format(Economy.getBalance(target.uuid)) + "&7."));
        notifyTarget(target.uuid, "You received &a" + Economy.format(amount) + "&7.");
    }

    @Subcommand("remove")
    @Syntax("<ign> <amount>")
    @CommandCompletion("@players")
    public void onRemove(CommandSender sender, String ign, String amountStr) {
        Target target = resolve(sender, ign);
        if (target == null) {
            return;
        }

        long amount = AmountParser.parse(amountStr);
        if (amount <= 0L) {
            sender.sendMessage(prefix("Invalid amount '&c" + amountStr + "&7'."));
            return;
        }
        if (Economy.getBalance(target.uuid) < amount) {
            sender.sendMessage(prefix("&f" + target.name + " &7does not have &a" + Economy.format(amount) + "&7."));
            return;
        }

        String reason = "eco remove by " + sender.getName();
        if (!Economy.remove(target.uuid, target.name, amount, reason)) {
            sender.sendMessage(prefix("Could not remove money from &f" + target.name + "&7."));
            return;
        }

        sender.sendMessage(prefix("Removed &a" + Economy.format(amount) + " &7from &f" + target.name
                + "&7. New balance: &a" + Economy.format(Economy.getBalance(target.uuid)) + "&7."));
        notifyTarget(target.uuid, "&a" + Economy.format(amount) + " &7was removed from your balance.");
    }

    private static void addLog(LogMenu menu, EconomyLog log) {
        String type = log.type() == null ? "" : log.type().toUpperCase();
        menu.add(
                materialFor(type),
                "&f" + log.name(),
                "&eType: &7" + StringUtil.title(type),
                "&eAmount: " + amountColor(type) + Economy.format(log.amount()),
                "&eBalance After: &a" + Economy.format(log.balanceAfter()),
                "&eReason: &7" + log.reason(),
                "&eTime: &7" + formatTime(log.createdAt())
        );
    }

    private static Material materialFor(String type) {
        return switch (type) {
            case "ADD" -> Material.EMERALD;
            case "REMOVE" -> Material.REDSTONE;
            case "SET" -> Material.GOLD_INGOT;
            default -> Material.PAPER;
        };
    }

    private static String amountColor(String type) {
        return switch (type) {
            case "ADD" -> "&a";
            case "REMOVE" -> "&c";
            case "SET" -> "&6";
            default -> "&7";
        };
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
    @Syntax("[ign]")
    @CommandCompletion("@players")
    public void onLogs(Player player, @Optional String ign) {
        UUID uuid = null;
        String displayName = null;
        if (ign != null && !ign.isBlank()) {
            Target target = resolve(player, ign);
            if (target == null) {
                return;
            }
            uuid = target.uuid;
            displayName = target.name;
        }

        List<EconomyLog> logs = uuid == null ? Economy.logs() : Economy.logs(uuid);
        String title = displayName == null ? "Economy Logs" : displayName + "'s Eco Logs";
        if (title.length() > 32) {
            title = title.substring(0, 32);
        }

        LogMenu menu = new LogMenu(title);
        for (EconomyLog log : logs) {
            addLog(menu, log);
        }
        menu.open(player);
    }

    private record Target(UUID uuid, String name) {
    }
}

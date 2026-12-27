package com.kartersanamo.rank;

import com.kartersanamo.core.util.ColorUtil;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class RankMessages {

    private static final String PREFIX = "&8&l[&b&lRank&8&l] ";

    private RankMessages() {
    }

    public static void error(CommandSender sender, String message) {
        send(sender, PREFIX + "&c" + message);
    }

    public static void info(CommandSender sender, String message) {
        send(sender, PREFIX + "&7" + message);
    }

    public static void success(CommandSender sender, String message) {
        send(sender, PREFIX + "&a" + message);
    }

    public static String color(String message) {
        return ColorUtil.translate(message);
    }

    private static void send(CommandSender sender, String message) {
        if (sender == null) {
            return;
        }
        String colored = ColorUtil.translate(message);
        if (sender instanceof Player player) {
            player.sendMessage(colored);
            return;
        }
        sender.sendMessage(colored);
    }
}

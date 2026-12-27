package com.kartersanamo.economy;

import org.bukkit.entity.Player;

import java.util.Locale;

public class Economy {

    public static boolean has(Player player, int amount) {
        return true;
    }

    public static void remove(Player player, int wager) {

    }

    public static void add(Player player, int wager) {
    }

    public static String format(int amount) {
        return String.format(Locale.US, "$%,d", amount);
    }
}

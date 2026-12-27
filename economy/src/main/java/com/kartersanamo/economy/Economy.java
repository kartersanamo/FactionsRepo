package com.kartersanamo.economy;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Public economy API. Every balance change goes through these methods and is logged.
 */
public final class Economy {

    private Economy() {
    }

    public static long getBalance(Player player) {
        return player == null ? 0L : getBalance(player.getUniqueId());
    }

    public static long getBalance(UUID uuid) {
        EconomyStore store = store();
        return store == null ? 0L : store.getBalance(uuid);
    }

    public static boolean has(Player player, long amount) {
        return player != null && amount >= 0L && getBalance(player) >= amount;
    }

    public static boolean add(Player player, long amount) {
        return add(player, amount, "unspecified");
    }

    public static boolean add(Player player, long amount, String reason) {
        return player != null && add(player.getUniqueId(), player.getName(), amount, reason);
    }

    public static boolean add(UUID uuid, String name, long amount, String reason) {
        EconomyStore store = store();
        return store != null && store.add(uuid, name, amount, reason);
    }

    public static boolean remove(Player player, long amount) {
        return remove(player, amount, "unspecified");
    }

    public static boolean remove(Player player, long amount, String reason) {
        return player != null && remove(player.getUniqueId(), player.getName(), amount, reason);
    }

    public static boolean remove(UUID uuid, String name, long amount, String reason) {
        EconomyStore store = store();
        return store != null && store.remove(uuid, name, amount, reason);
    }

    public static boolean set(Player player, long amount) {
        return set(player, amount, "unspecified");
    }

    public static boolean set(Player player, long amount, String reason) {
        return player != null && set(player.getUniqueId(), player.getName(), amount, reason);
    }

    public static boolean set(UUID uuid, String name, long amount, String reason) {
        EconomyStore store = store();
        return store != null && store.set(uuid, name, amount, reason);
    }

    public static boolean pay(Player from, UUID toUuid, String toName, long amount) {
        EconomyStore store = store();
        return from != null
                && store != null
                && store.pay(from.getUniqueId(), from.getName(), toUuid, toName, amount);
    }

    public static List<EconomyAccount> top(int limit) {
        EconomyStore store = store();
        return store == null ? Collections.emptyList() : store.top(limit);
    }

    public static List<EconomyLog> logs() {
        EconomyStore store = store();
        return store == null ? Collections.emptyList() : store.logs(null);
    }

    public static List<EconomyLog> logs(UUID uuid) {
        EconomyStore store = store();
        return store == null ? Collections.emptyList() : store.logs(uuid);
    }

    public static List<EconomyLog> logs(OfflinePlayer player) {
        return player == null ? Collections.emptyList() : logs(player.getUniqueId());
    }

    public static String format(long amount) {
        return String.format(Locale.US, "$%,d", amount);
    }

    private static EconomyStore store() {
        EconomyPlugin plugin = EconomyPlugin.getInstance();
        if (plugin == null || !plugin.isEnabled()) {
            return null;
        }
        return plugin.getStore();
    }
}

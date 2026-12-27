package com.kartersanamo.permission;

import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;

/**
 * Public permission API for other plugins.
 */
public final class PermissionAPI {

    private PermissionAPI() {
    }

    public static boolean has(Player player, String permission) {
        PermissionManager manager = manager();
        return manager != null && manager.has(player, permission);
    }

    public static PermissionCheck checkPlayer(UUID uuid, String permission) {
        PermissionManager manager = manager();
        return manager == null ? PermissionCheck.unset() : manager.checkPlayer(uuid, permission);
    }

    public static PermissionCheck checkRank(String rankId, String permission) {
        PermissionManager manager = manager();
        return manager == null ? PermissionCheck.unset() : manager.checkRank(rankId, permission);
    }

    public static Map<String, Boolean> rankNodes(String rankId) {
        PermissionManager manager = manager();
        return manager == null ? Map.of() : manager.rankNodes(rankId);
    }

    public static boolean give(String rankId, String permission) {
        PermissionManager manager = manager();
        return manager != null && manager.give(rankId, permission);
    }

    public static boolean take(String rankId, String permission) {
        PermissionManager manager = manager();
        return manager != null && manager.take(rankId, permission);
    }

    public static boolean deny(String rankId, String permission) {
        PermissionManager manager = manager();
        return manager != null && manager.deny(rankId, permission);
    }

    private static PermissionManager manager() {
        PermissionPlugin plugin = PermissionPlugin.getInstance();
        return plugin == null ? null : plugin.getPermissionManager();
    }
}

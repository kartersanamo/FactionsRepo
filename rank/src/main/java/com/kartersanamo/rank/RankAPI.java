package com.kartersanamo.rank;

import java.util.List;
import java.util.UUID;

/**
 * Public rank API used by Permission and other plugins.
 */
public final class RankAPI {

    private RankAPI() {
    }

    public static String defaultRank() {
        RankManager manager = manager();
        return manager == null ? "member" : manager.defaultRank();
    }

    public static boolean hasRank(String rankId) {
        RankManager manager = manager();
        return manager != null && manager.hasRank(rankId);
    }

    public static Rank getRankData(String rankId) {
        RankManager manager = manager();
        return manager == null ? null : manager.getRankData(rankId);
    }

    public static List<Rank> getRanks() {
        RankManager manager = manager();
        return manager == null ? List.of() : manager.getRanks();
    }

    public static List<String> rankIds() {
        RankManager manager = manager();
        return manager == null ? List.of() : manager.rankIds();
    }

    /**
     * Inherit chain from the lowest parent to {@code rankId}.
     */
    public static List<String> inheritChain(String rankId) {
        RankManager manager = manager();
        return manager == null ? List.of() : manager.inheritChain(rankId);
    }

    public static String getRank(UUID uuid) {
        RankManager manager = manager();
        return manager == null ? defaultRank() : manager.getRank(uuid);
    }

    public static String getRank(String name) {
        RankManager manager = manager();
        return manager == null ? defaultRank() : manager.getRank(name);
    }

    public static boolean setRank(UUID uuid, String name, String rankId) {
        RankManager manager = manager();
        return manager != null && manager.setRank(uuid, name, rankId);
    }

    public static UUID resolveUuid(String name) {
        RankManager manager = manager();
        return manager == null ? null : manager.resolveUuid(name);
    }

    public static String resolveName(UUID uuid) {
        RankManager manager = manager();
        return manager == null ? "Unknown" : manager.resolveName(uuid);
    }

    private static RankManager manager() {
        RankPlugin plugin = RankPlugin.getInstance();
        return plugin == null ? null : plugin.getRankManager();
    }
}

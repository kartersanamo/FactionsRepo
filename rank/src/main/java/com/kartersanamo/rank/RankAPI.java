package com.kartersanamo.rank;

import com.kartersanamo.core.util.ColorUtil;
import org.bukkit.entity.Player;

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

    public static String resolveId(String rankId) {
        RankManager manager = manager();
        return manager == null ? null : manager.resolveId(rankId);
    }

    public static Rank getRankData(String rankId) {
        RankManager manager = manager();
        return manager == null ? null : manager.getRankData(rankId);
    }

    public static Rank rankOf(UUID uuid) {
        RankManager manager = manager();
        return manager == null ? null : manager.rankOf(uuid);
    }

    public static Rank rankOf(Player player) {
        return player == null ? null : rankOf(player.getUniqueId());
    }

    public static List<Rank> getRanks() {
        RankManager manager = manager();
        return manager == null ? List.of() : manager.getRanks();
    }

    public static List<Rank> getPlayerRanks() {
        return getRanks().stream().filter(Rank::playerRank).toList();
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

    public static String getDisplayName(UUID uuid) {
        Rank rank = rankOf(uuid);
        return rank == null ? defaultRank() : rank.displayName();
    }

    public static String getFormattedName(UUID uuid) {
        Rank rank = rankOf(uuid);
        String ign = resolveName(uuid);
        if (rank == null) {
            return ign;
        }
        return ColorUtil.translate(rank.formattedName(ign));
    }

    public static String getFormattedName(Player player) {
        return player == null ? "Unknown" : getFormattedName(player.getUniqueId());
    }

    /**
     * Bracketed rank tag and name used in public chat, for example
     * {@code &8&l<&4&lOwner&8&l> &4sanamomc}.
     */
    public static String getChatName(UUID uuid) {
        Rank rank = rankOf(uuid);
        String ign = resolveName(uuid);
        if (rank == null) {
            return ign;
        }
        return ColorUtil.translate(rank.chatName(ign));
    }

    public static String getChatName(Player player) {
        return player == null ? "Unknown" : getChatName(player.getUniqueId());
    }

    public static String getPrefix(UUID uuid) {
        Rank rank = rankOf(uuid);
        return rank == null ? "" : rank.tagFormat() + " &r&f";
    }

    public static String getColor(UUID uuid) {
        Rank rank = rankOf(uuid);
        return rank == null ? "&f" : rank.color();
    }

    public static boolean isStaff(UUID uuid) {
        Rank rank = rankOf(uuid);
        return rank != null && rank.staff();
    }

    public static boolean setRank(UUID uuid, String name, String rankId) {
        RankManager manager = manager();
        return manager != null && manager.setRank(uuid, name, rankId);
    }

    public static Rank nextRank(String rankId) {
        RankManager manager = manager();
        return manager == null ? null : manager.nextRank(rankId);
    }

    public static Rank previousRank(String rankId) {
        RankManager manager = manager();
        return manager == null ? null : manager.previousRank(rankId);
    }

    public static List<RankedPlayer> storedPlayers() {
        RankManager manager = manager();
        return manager == null ? List.of() : manager.storedPlayers();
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

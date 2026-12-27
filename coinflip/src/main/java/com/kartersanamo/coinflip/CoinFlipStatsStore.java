package com.kartersanamo.coinflip;

import com.kartersanamo.database.Database;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class CoinFlipStatsStore {

    public static final String DATABASE = "coinflip";

    private static final String SCHEMA = """
            CREATE TABLE IF NOT EXISTS matches (
              id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
              creator_uuid CHAR(36) NOT NULL,
              creator_name VARCHAR(32) NOT NULL,
              opponent_uuid CHAR(36) NOT NULL,
              opponent_name VARCHAR(32) NOT NULL,
              wager INT NOT NULL,
              creator_side VARCHAR(8) NOT NULL,
              winner_uuid CHAR(36) NOT NULL,
              played_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
              INDEX idx_creator (creator_uuid),
              INDEX idx_opponent (opponent_uuid),
              INDEX idx_winner (winner_uuid)
            )
            """;

    private static final String INSERT_MATCH = """
            INSERT INTO matches (
              creator_uuid, creator_name, opponent_uuid, opponent_name, wager, creator_side, winner_uuid
            ) VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String STATS_QUERY = """
            SELECT
              COALESCE(SUM(CASE WHEN winner_uuid = ? THEN 1 ELSE 0 END), 0) AS wins,
              COALESCE(SUM(CASE WHEN winner_uuid <> ? THEN 1 ELSE 0 END), 0) AS losses,
              COALESCE(SUM(CASE WHEN winner_uuid = ? THEN wager ELSE 0 END), 0) AS won_amount,
              COALESCE(SUM(CASE WHEN winner_uuid <> ? THEN wager ELSE 0 END), 0) AS lost_amount
            FROM matches
            WHERE creator_uuid = ? OR opponent_uuid = ?
            """;

    private static final String NAME_LOOKUP = """
            SELECT creator_uuid AS uuid FROM matches WHERE LOWER(creator_name) = LOWER(?)
            UNION
            SELECT opponent_uuid AS uuid FROM matches WHERE LOWER(opponent_name) = LOWER(?)
            LIMIT 1
            """;

    private static final String LAST_NAME = """
            SELECT creator_name AS name FROM matches WHERE creator_uuid = ?
            UNION ALL
            SELECT opponent_name AS name FROM matches WHERE opponent_uuid = ?
            LIMIT 1
            """;

    private static final String ALL_MATCHES = """
            SELECT id, creator_uuid, creator_name, opponent_uuid, opponent_name, wager, creator_side, winner_uuid, played_at
            FROM matches
            ORDER BY played_at DESC, id DESC
            """;

    private static final String PLAYER_MATCHES = """
            SELECT id, creator_uuid, creator_name, opponent_uuid, opponent_name, wager, creator_side, winner_uuid, played_at
            FROM matches
            WHERE creator_uuid = ? OR opponent_uuid = ?
            ORDER BY played_at DESC, id DESC
            """;

    private static final String PLAYER_WINS = """
            SELECT id, creator_uuid, creator_name, opponent_uuid, opponent_name, wager, creator_side, winner_uuid, played_at
            FROM matches
            WHERE (creator_uuid = ? OR opponent_uuid = ?) AND winner_uuid = ?
            ORDER BY played_at DESC, id DESC
            """;

    private static final String PLAYER_LOSSES = """
            SELECT id, creator_uuid, creator_name, opponent_uuid, opponent_name, wager, creator_side, winner_uuid, played_at
            FROM matches
            WHERE (creator_uuid = ? OR opponent_uuid = ?) AND winner_uuid <> ?
            ORDER BY played_at DESC, id DESC
            """;

    private static int asInt(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        return 0;
    }

    public boolean setup() {
        return Database.create(DATABASE, SCHEMA);
    }

    public void record(CoinFlip coinFlip) {
        Player creator = coinFlip.getCreator();
        Player opponent = coinFlip.getOpponent();
        Player winner = coinFlip.getWinner();
        if (creator == null || opponent == null || winner == null) {
            return;
        }

        int updated = Database.execute(
                DATABASE,
                INSERT_MATCH,
                creator.getUniqueId().toString(),
                creator.getName(),
                opponent.getUniqueId().toString(),
                opponent.getName(),
                coinFlip.getWager(),
                coinFlip.getCoinFlipSide().name(),
                winner.getUniqueId().toString()
        );
        if (updated < 0) {
            CoinFlipPlugin.getInstance().getLogger().severe("Failed to save coinflip match for " + creator.getName());
        }
    }

    public CoinFlipStats getStats(UUID uuid) {
        if (uuid == null) {
            return CoinFlipStats.EMPTY;
        }

        String id = uuid.toString();
        List<Map<String, Object>> rows = Database.query(DATABASE, STATS_QUERY, id, id, id, id, id, id);
        if (rows.isEmpty()) {
            return CoinFlipStats.EMPTY;
        }

        Map<String, Object> row = rows.getFirst();
        return new CoinFlipStats(
                asInt(row.get("wins")),
                asInt(row.get("losses")),
                asInt(row.get("won_amount")),
                asInt(row.get("lost_amount"))
        );
    }

    public UUID resolvePlayer(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }

        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.getName().equalsIgnoreCase(name) || player.getDisguisedName().equalsIgnoreCase(name)) {
                return player.getUniqueId();
            }
        }

        List<Map<String, Object>> rows = Database.query(DATABASE, NAME_LOOKUP, name, name);
        if (!rows.isEmpty()) {
            Object uuid = rows.getFirst().get("uuid");
            if (uuid != null) {
                try {
                    return UUID.fromString(uuid.toString());
                } catch (IllegalArgumentException ignored) {
                }
            }
        }

        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(name);
        if (offlinePlayer != null && (offlinePlayer.isOnline() || offlinePlayer.hasPlayedBefore())) {
            return offlinePlayer.getUniqueId();
        }
        return null;
    }

    public String resolveName(UUID uuid) {
        Player online = Bukkit.getPlayer(uuid);
        if (online != null) {
            return online.getName();
        }

        String id = uuid.toString();
        List<Map<String, Object>> rows = Database.query(DATABASE, LAST_NAME, id, id);
        if (!rows.isEmpty() && rows.getFirst().get("name") != null) {
            return rows.getFirst().get("name").toString();
        }

        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(uuid);
        if (offlinePlayer.getName() != null) {
            return offlinePlayer.getName();
        }
        return uuid.toString();
    }

    private static long asLong(Object value) {
        if (value instanceof Number number) {
            return number.longValue();
        }
        return 0L;
    }

    private static String asString(Object value) {
        return value == null ? "" : value.toString();
    }

    public List<CoinFlipMatch> listMatches(UUID uuid, String result) {
        List<Map<String, Object>> rows;
        if (uuid == null) {
            rows = Database.query(DATABASE, ALL_MATCHES);
        } else {
            String id = uuid.toString();
            if ("won".equalsIgnoreCase(result)) {
                rows = Database.query(DATABASE, PLAYER_WINS, id, id, id);
            } else if ("lost".equalsIgnoreCase(result)) {
                rows = Database.query(DATABASE, PLAYER_LOSSES, id, id, id);
            } else {
                rows = Database.query(DATABASE, PLAYER_MATCHES, id, id);
            }
        }

        List<CoinFlipMatch> matches = new ArrayList<>(rows.size());
        for (Map<String, Object> row : rows) {
            matches.add(new CoinFlipMatch(
                    asLong(row.get("id")),
                    asString(row.get("creator_uuid")),
                    asString(row.get("creator_name")),
                    asString(row.get("opponent_uuid")),
                    asString(row.get("opponent_name")),
                    asInt(row.get("wager")),
                    asString(row.get("creator_side")),
                    asString(row.get("winner_uuid")),
                    row.get("played_at")
            ));
        }
        return matches;
    }
}

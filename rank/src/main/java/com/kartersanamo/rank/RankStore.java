package com.kartersanamo.rank;

import com.kartersanamo.database.Database;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

final class RankStore {

    static final String DATABASE = "rank";

    private static final String SCHEMA = """
            CREATE TABLE IF NOT EXISTS players (
              uuid CHAR(36) NOT NULL PRIMARY KEY,
              name VARCHAR(32) NOT NULL,
              rank_id VARCHAR(64) NOT NULL,
              updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
              INDEX idx_name (name)
            )
            """;

    private final Map<UUID, String> ranks = new ConcurrentHashMap<>();
    private final Map<UUID, String> names = new ConcurrentHashMap<>();
    private final Map<String, UUID> namesToUuid = new ConcurrentHashMap<>();

    private static String cleanName(String name, UUID uuid) {
        if (name == null || name.isBlank()) {
            return uuid.toString();
        }
        return name.length() > 32 ? name.substring(0, 32) : name;
    }

    private static String asString(Object value) {
        return value == null ? "" : value.toString();
    }

    private static UUID parseUuid(Object raw) {
        if (raw == null) {
            return null;
        }
        try {
            return UUID.fromString(raw.toString());
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    boolean setup() {
        return Database.create(DATABASE, SCHEMA);
    }

    String getRank(UUID uuid) {
        return uuid == null ? null : ranks.get(uuid);
    }

    String getName(UUID uuid) {
        return uuid == null ? null : names.get(uuid);
    }

    void load(UUID uuid, String name, String defaultRank) {
        if (uuid == null) {
            return;
        }
        String playerName = cleanName(name, uuid);
        rememberName(uuid, playerName);

        List<Map<String, Object>> rows = Database.query(
                DATABASE,
                "SELECT name, rank_id FROM players WHERE uuid = ?",
                uuid.toString()
        );
        if (rows.isEmpty()) {
            ranks.put(uuid, defaultRank);
            Database.execute(
                    DATABASE,
                    "INSERT INTO players (uuid, name, rank_id) VALUES (?, ?, ?)",
                    uuid.toString(),
                    playerName,
                    defaultRank
            );
            return;
        }

        Map<String, Object> row = rows.getFirst();
        String storedName = asString(row.get("name"));
        if (!storedName.isBlank()) {
            rememberName(uuid, storedName);
        }
        String storedRank = asString(row.get("rank_id")).toLowerCase(Locale.ROOT);
        ranks.put(uuid, storedRank.isBlank() ? defaultRank : storedRank);
        if (!playerName.equals(names.get(uuid))) {
            rememberName(uuid, playerName);
            Database.execute(
                    DATABASE,
                    "UPDATE players SET name = ? WHERE uuid = ?",
                    playerName,
                    uuid.toString()
            );
        }
    }

    void unload(UUID uuid) {
        if (uuid == null) {
            return;
        }
        ranks.remove(uuid);
    }

    boolean save(UUID uuid, String name, String rankId) {
        if (uuid == null || rankId == null) {
            return false;
        }
        String playerName = cleanName(name, uuid);
        rememberName(uuid, playerName);
        ranks.put(uuid, rankId);
        int updated = Database.execute(
                DATABASE,
                """
                        INSERT INTO players (uuid, name, rank_id) VALUES (?, ?, ?)
                        ON DUPLICATE KEY UPDATE name = VALUES(name), rank_id = VALUES(rank_id)
                        """,
                uuid.toString(),
                playerName,
                rankId
        );
        return updated >= 0;
    }

    UUID resolveUuid(String input) {
        if (input == null || input.isBlank()) {
            return null;
        }
        Player online = Bukkit.getPlayerExact(input);
        if (online != null) {
            return online.getUniqueId();
        }
        UUID cached = namesToUuid.get(input.toLowerCase(Locale.ROOT));
        if (cached != null) {
            return cached;
        }
        List<Map<String, Object>> rows = Database.query(
                DATABASE,
                "SELECT uuid, name FROM players WHERE LOWER(name) = ? LIMIT 1",
                input.toLowerCase(Locale.ROOT)
        );
        if (!rows.isEmpty()) {
            UUID uuid = parseUuid(rows.getFirst().get("uuid"));
            if (uuid != null) {
                rememberName(uuid, asString(rows.getFirst().get("name")));
                return uuid;
            }
        }
        OfflinePlayer offline = Bukkit.getOfflinePlayer(input);
        if (offline != null && (offline.hasPlayedBefore() || offline.isOnline())) {
            return offline.getUniqueId();
        }
        return null;
    }

    String resolveName(UUID uuid) {
        if (uuid == null) {
            return "Unknown";
        }
        String cached = names.get(uuid);
        if (cached != null && !cached.isBlank()) {
            return cached;
        }
        Player online = Bukkit.getPlayer(uuid);
        if (online != null) {
            rememberName(uuid, online.getName());
            return online.getName();
        }
        List<Map<String, Object>> rows = Database.query(
                DATABASE,
                "SELECT name FROM players WHERE uuid = ?",
                uuid.toString()
        );
        if (!rows.isEmpty()) {
            String stored = asString(rows.getFirst().get("name"));
            if (!stored.isBlank()) {
                rememberName(uuid, stored);
                return stored;
            }
        }
        OfflinePlayer offline = Bukkit.getOfflinePlayer(uuid);
        return offline.getName() == null ? uuid.toString() : offline.getName();
    }

    List<RankedPlayer> listPlayers() {
        List<RankedPlayer> players = new java.util.ArrayList<>();
        for (Map<String, Object> row : Database.query(
                DATABASE,
                "SELECT uuid, name, rank_id FROM players ORDER BY name"
        )) {
            UUID uuid = parseUuid(row.get("uuid"));
            if (uuid == null) {
                continue;
            }
            String name = asString(row.get("name"));
            String rankId = asString(row.get("rank_id")).toLowerCase(Locale.ROOT);
            rememberName(uuid, name);
            players.add(new RankedPlayer(uuid, name.isBlank() ? uuid.toString() : name, rankId));
        }
        return players;
    }

    String lookupStoredRank(UUID uuid, String defaultRank) {
        if (uuid == null) {
            return defaultRank;
        }
        String cached = ranks.get(uuid);
        if (cached != null) {
            return cached;
        }
        List<Map<String, Object>> rows = Database.query(
                DATABASE,
                "SELECT rank_id FROM players WHERE uuid = ?",
                uuid.toString()
        );
        if (rows.isEmpty()) {
            return defaultRank;
        }
        String stored = asString(rows.getFirst().get("rank_id")).toLowerCase(Locale.ROOT);
        return stored.isBlank() ? defaultRank : stored;
    }

    private void rememberName(UUID uuid, String name) {
        if (uuid == null || name == null || name.isBlank()) {
            return;
        }
        String previous = names.put(uuid, name);
        if (previous != null) {
            namesToUuid.remove(previous.toLowerCase(Locale.ROOT), uuid);
        }
        namesToUuid.put(name.toLowerCase(Locale.ROOT), uuid);
    }
}

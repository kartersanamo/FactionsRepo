package com.kartersanamo.permission;

import com.kartersanamo.database.Database;
import com.kartersanamo.rank.RankAPI;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

final class PermissionStore {

    static final String DATABASE = "permission";

    private static final String SCHEMA = """
            CREATE TABLE IF NOT EXISTS rank_permissions (
              rank_id VARCHAR(64) NOT NULL,
              permission VARCHAR(191) NOT NULL,
              value TINYINT(1) NOT NULL,
              PRIMARY KEY (rank_id, permission)
            )
            """;

    private final Map<String, Map<String, Boolean>> cache = new ConcurrentHashMap<>();

    private static String asString(Object value) {
        return value == null ? "" : value.toString();
    }

    private static boolean asBoolean(Object value) {
        if (value instanceof Boolean bool) {
            return bool;
        }
        if (value instanceof Number number) {
            return number.intValue() != 0;
        }
        return value != null && Boolean.parseBoolean(value.toString());
    }

    boolean setup() {
        return Database.create(DATABASE, SCHEMA);
    }

    void load() {
        cache.clear();
        for (String rankId : RankAPI.rankIds()) {
            cache.put(rankId, new ConcurrentHashMap<>());
        }
        for (Map<String, Object> row : Database.query(
                DATABASE,
                "SELECT rank_id, permission, value FROM rank_permissions"
        )) {
            String rankId = asString(row.get("rank_id")).toLowerCase(Locale.ROOT);
            String permission = asString(row.get("permission")).toLowerCase(Locale.ROOT);
            if (rankId.isBlank() || permission.isBlank()) {
                continue;
            }
            cache.computeIfAbsent(rankId, key -> new ConcurrentHashMap<>())
                    .put(permission, asBoolean(row.get("value")));
        }
    }

    boolean isEmpty() {
        for (Map<String, Boolean> nodes : cache.values()) {
            if (!nodes.isEmpty()) {
                return false;
            }
        }
        return Database.query(DATABASE, "SELECT rank_id FROM rank_permissions LIMIT 1").isEmpty();
    }

    Map<String, Boolean> nodes(String rankId) {
        if (rankId == null) {
            return Map.of();
        }
        Map<String, Boolean> nodes = cache.get(rankId.toLowerCase(Locale.ROOT));
        if (nodes == null) {
            return Map.of();
        }
        return new LinkedHashMap<>(nodes);
    }

    boolean set(String rankId, String permission, boolean value) {
        String rank = rankId.toLowerCase(Locale.ROOT);
        String node = permission.toLowerCase(Locale.ROOT);
        int updated = Database.execute(
                DATABASE,
                """
                        INSERT INTO rank_permissions (rank_id, permission, value) VALUES (?, ?, ?)
                        ON DUPLICATE KEY UPDATE value = VALUES(value)
                        """,
                rank,
                node,
                value ? 1 : 0
        );
        if (updated < 0) {
            return false;
        }
        cache.computeIfAbsent(rank, key -> new ConcurrentHashMap<>()).put(node, value);
        return true;
    }

    boolean unset(String rankId, String permission) {
        String rank = rankId.toLowerCase(Locale.ROOT);
        String node = permission.toLowerCase(Locale.ROOT);
        int updated = Database.execute(
                DATABASE,
                "DELETE FROM rank_permissions WHERE rank_id = ? AND permission = ?",
                rank,
                node
        );
        if (updated < 0) {
            return false;
        }
        Map<String, Boolean> nodes = cache.get(rank);
        if (nodes != null) {
            nodes.remove(node);
        }
        return true;
    }

    boolean clear(String rankId) {
        String rank = rankId.toLowerCase(Locale.ROOT);
        int updated = Database.execute(
                DATABASE,
                "DELETE FROM rank_permissions WHERE rank_id = ?",
                rank
        );
        if (updated < 0) {
            return false;
        }
        cache.put(rank, new ConcurrentHashMap<>());
        return true;
    }

    List<String> knownNodes() {
        return cache.values().stream()
                .flatMap(nodes -> nodes.keySet().stream())
                .distinct()
                .sorted()
                .toList();
    }
}

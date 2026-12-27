package com.kartersanamo.hub.realm;

import com.kartersanamo.database.Database;
import com.kartersanamo.hub.HubPlugin;

import java.util.List;
import java.util.Map;

public final class RealmCacheStore {
    static final String DATABASE = "hub";

    private static final String SCHEMA = """
            CREATE TABLE IF NOT EXISTS realm_cache (
              id TINYINT NOT NULL PRIMARY KEY,
              game VARCHAR(32) NOT NULL,
              theme VARCHAR(32) NOT NULL,
              version VARCHAR(16) NOT NULL,
              started_at BIGINT NOT NULL,
              grace_ends_at BIGINT NOT NULL
            )
            """;

    private RealmCacheStore() {
    }

    public static boolean setup() {
        return Database.create(DATABASE, SCHEMA);
    }

    public static RealmStatus load() {
        List<Map<String, Object>> rows = Database.query(
                DATABASE,
                "SELECT game, theme, version, started_at, grace_ends_at FROM realm_cache WHERE id = 1"
        );
        if (!rows.isEmpty()) {
            Map<String, Object> row = rows.getFirst();
            return new RealmStatus(
                    asString(row.get("game"), "Factions"),
                    asString(row.get("theme"), "Nature"),
                    asString(row.get("version"), "1.8.9"),
                    asLong(row.get("started_at")),
                    asLong(row.get("grace_ends_at"))
            );
        }

        HubPlugin plugin = HubPlugin.getInstance();
        if (plugin != null && HubPlugin.config().raw().isConfigurationSection("realm-cache")) {
            RealmStatus migrated = new RealmStatus(
                    HubPlugin.config().getString("realm-cache.game", "Factions"),
                    HubPlugin.config().getString("realm-cache.theme", "Nature"),
                    HubPlugin.config().getString("realm-cache.version", "1.8.9"),
                    HubPlugin.config().getLong("realm-cache.started-at", 0L),
                    HubPlugin.config().getLong("realm-cache.grace-ends-at", 0L)
            );
            save(migrated);
            HubPlugin.config().raw().set("realm-cache", null);
            HubPlugin.config().save();
            return migrated;
        }
        return RealmStatus.unknown();
    }

    public static void save(RealmStatus status) {
        Database.execute(
                DATABASE,
                """
                        INSERT INTO realm_cache (id, game, theme, version, started_at, grace_ends_at)
                        VALUES (1, ?, ?, ?, ?, ?)
                        ON DUPLICATE KEY UPDATE
                          game = VALUES(game),
                          theme = VALUES(theme),
                          version = VALUES(version),
                          started_at = VALUES(started_at),
                          grace_ends_at = VALUES(grace_ends_at)
                        """,
                status.game(),
                status.theme(),
                status.version(),
                status.startedAt(),
                status.graceEndsAt()
        );
    }

    private static String asString(Object value, String fallback) {
        return value == null || value.toString().isBlank() ? fallback : value.toString();
    }

    private static long asLong(Object value) {
        return value instanceof Number number ? number.longValue() : 0L;
    }
}

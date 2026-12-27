package com.kartersanamo.database;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Minimal API for other plugins. Connection, pooling, schema setup, and query
 * execution all live in this plugin.
 */
public final class Database {

    private Database() {
    }

    /**
     * Creates the named MySQL database if needed and applies {@code schema}.
     * Schema may contain multiple statements separated by {@code ;}.
     */
    public static boolean create(String name, String schema) {
        DatabaseManager manager = manager();
        return manager != null && manager.create(name, schema);
    }

    /**
     * Runs INSERT / UPDATE / DELETE / DDL. Returns affected rows, or {@code -1} on failure.
     */
    public static int execute(String database, String sql, Object... params) {
        DatabaseManager manager = manager();
        if (manager == null) {
            return -1;
        }
        return manager.execute(database, sql, params);
    }

    /**
     * Runs SELECT and returns each row as a column-name map. Empty on failure.
     */
    public static List<Map<String, Object>> query(String database, String sql, Object... params) {
        DatabaseManager manager = manager();
        if (manager == null) {
            return Collections.emptyList();
        }
        return manager.query(database, sql, params);
    }

    /**
     * Runs {@code work} in a single SQL transaction. Rolls back on failure.
     */
    public static boolean transaction(String database, DatabaseTransaction work) {
        DatabaseManager manager = manager();
        return manager != null && manager.transaction(database, work);
    }

    private static DatabaseManager manager() {
        DatabasePlugin plugin = DatabasePlugin.getInstance();
        if (plugin == null) {
            return null;
        }
        return plugin.getManager();
    }
}

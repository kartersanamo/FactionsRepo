package com.kartersanamo.database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.regex.Pattern;

final class DatabaseManager {

    private static final Pattern DATABASE_NAME = Pattern.compile("[A-Za-z][A-Za-z0-9_]{0,63}");

    private final DatabasePlugin plugin;
    private final Map<String, HikariDataSource> pools = new ConcurrentHashMap<>();

    private String host;
    private int port;
    private String username;
    private String password;
    private String prefix;
    private int poolSize;
    private HikariDataSource serverPool;

    DatabaseManager(DatabasePlugin plugin) {
        this.plugin = plugin;
    }

    static void bind(PreparedStatement statement, Object... params) throws SQLException {
        if (params == null) {
            return;
        }
        for (int i = 0; i < params.length; i++) {
            statement.setObject(i + 1, params[i]);
        }
    }

    static List<Map<String, Object>> readRows(ResultSet resultSet) throws SQLException {
        ResultSetMetaData meta = resultSet.getMetaData();
        int columns = meta.getColumnCount();
        List<Map<String, Object>> rows = new ArrayList<>();
        while (resultSet.next()) {
            Map<String, Object> row = new LinkedHashMap<>();
            for (int i = 1; i <= columns; i++) {
                row.put(meta.getColumnLabel(i), normalize(resultSet.getObject(i)));
            }
            rows.add(row);
        }
        return rows;
    }

    private static Object normalize(Object value) {
        if (value instanceof BigDecimal decimal) {
            if (decimal.scale() <= 0) {
                return decimal.longValue();
            }
            return decimal.doubleValue();
        }
        if (value instanceof BigInteger bigInteger) {
            return bigInteger.longValue();
        }
        return value;
    }

    private static List<String> splitStatements(String schema) {
        List<String> statements = new ArrayList<>();
        for (String part : schema.split(";")) {
            String sql = part.trim();
            if (!sql.isEmpty()) {
                sql = stripComments(sql);
            }
            if (!sql.isEmpty()) {
                statements.add(sql);
            }
        }
        return statements;
    }

    private static String stripComments(String sql) {
        StringBuilder cleaned = new StringBuilder();
        for (String line : sql.split("\n")) {
            String trimmed = line.trim();
            if (!trimmed.startsWith("--")) {
                cleaned.append(line).append('\n');
            }
        }
        return cleaned.toString().trim();
    }

    boolean connect() {
        host = plugin.getPluginConfig().getString("mysql.host", "localhost");
        port = plugin.getPluginConfig().getInt("mysql.port", 3306);
        username = plugin.getPluginConfig().getString("mysql.username", "root");
        password = plugin.getPluginConfig().getString("mysql.password", "");
        prefix = plugin.getPluginConfig().getString("mysql.database-prefix", "");
        poolSize = plugin.getPluginConfig().getInt("mysql.pool-size", 10, 1, 50);

        if (prefix == null) {
            prefix = "";
        }
        if (!prefix.isEmpty() && !prefix.matches("[A-Za-z0-9_]+")) {
            plugin.getLogger().severe("Invalid mysql.database-prefix: " + prefix);
            return false;
        }

        try {
            serverPool = createPool(null, Math.max(1, Math.min(2, poolSize)));
            try (Connection connection = serverPool.getConnection();
                 Statement statement = connection.createStatement()) {
                statement.execute("SELECT 1");
            }
            plugin.getLogger().info("Connected to MySQL at " + host + ":" + port);
            return true;
        } catch (Exception exception) {
            plugin.getLogger().log(Level.SEVERE,
                    "MySQL connection failed to " + host + ":" + port
                            + ". Is the server running, and do plugins/Database/config.yml credentials match?",
                    exception);
            close();
            return false;
        }
    }

    boolean create(String name, String schema) {
        String database = resolveName(name);
        if (database == null) {
            plugin.getLogger().severe("Invalid database name: " + name);
            return false;
        }
        if (serverPool == null) {
            plugin.getLogger().severe("Database plugin is not connected.");
            return false;
        }

        try (Connection connection = serverPool.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("CREATE DATABASE IF NOT EXISTS `" + database + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
        } catch (SQLException exception) {
            plugin.getLogger().log(Level.SEVERE, "Could not create database " + database, exception);
            return false;
        }

        HikariDataSource pool = pools.computeIfAbsent(database, key -> createPool(key, poolSize));
        if (schema == null || schema.isBlank()) {
            return true;
        }

        try (Connection connection = pool.getConnection();
             Statement statement = connection.createStatement()) {
            for (String sql : splitStatements(schema)) {
                statement.execute(sql);
            }
            return true;
        } catch (SQLException exception) {
            plugin.getLogger().log(Level.SEVERE, "Could not apply schema for " + database, exception);
            return false;
        }
    }

    int execute(String database, String sql, Object... params) {
        HikariDataSource pool = pool(database);
        if (pool == null) {
            return -1;
        }

        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, params);
            return statement.executeUpdate();
        } catch (SQLException exception) {
            plugin.getLogger().log(Level.SEVERE, "Execute failed on " + database + ": " + sql, exception);
            return -1;
        }
    }

    List<Map<String, Object>> query(String database, String sql, Object... params) {
        HikariDataSource pool = pool(database);
        if (pool == null) {
            return Collections.emptyList();
        }

        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, params);
            try (ResultSet resultSet = statement.executeQuery()) {
                return readRows(resultSet);
            }
        } catch (SQLException exception) {
            plugin.getLogger().log(Level.SEVERE, "Query failed on " + database + ": " + sql, exception);
            return Collections.emptyList();
        }
    }

    boolean transaction(String database, DatabaseTransaction work) {
        HikariDataSource pool = pool(database);
        if (pool == null || work == null) {
            return false;
        }

        try (Connection connection = pool.getConnection()) {
            boolean previous = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                work.run(new DatabaseSession(connection));
                connection.commit();
                return true;
            } catch (Exception exception) {
                connection.rollback();
                plugin.getLogger().log(Level.SEVERE, "Transaction failed on " + database, exception);
                return false;
            } finally {
                connection.setAutoCommit(previous);
            }
        } catch (SQLException exception) {
            plugin.getLogger().log(Level.SEVERE, "Could not start transaction on " + database, exception);
            return false;
        }
    }

    void close() {
        for (HikariDataSource pool : pools.values()) {
            pool.close();
        }
        pools.clear();
        if (serverPool != null) {
            serverPool.close();
            serverPool = null;
        }
    }

    private HikariDataSource pool(String name) {
        String database = resolveName(name);
        if (database == null) {
            plugin.getLogger().severe("Invalid database name: " + name);
            return null;
        }
        HikariDataSource pool = pools.get(database);
        if (pool == null) {
            plugin.getLogger().severe("Database '" + name + "' has not been created yet. Call Database.create first.");
        }
        return pool;
    }

    private String resolveName(String name) {
        if (name == null || !DATABASE_NAME.matcher(name).matches()) {
            return null;
        }
        String database = prefix + name;
        if (database.length() > 64) {
            return null;
        }
        return database;
    }

    private HikariDataSource createPool(String database, int size) {
        HikariConfig config = new HikariConfig();
        config.setPoolName(database == null ? "Database-Server" : "Database-" + database);
        config.setJdbcUrl(jdbcUrl(database));
        config.setUsername(username);
        config.setPassword(password == null ? "" : password);
        config.setMaximumPoolSize(size);
        config.setMinimumIdle(1);
        config.setConnectionTimeout(5_000);
        config.setDriverClassName("com.kartersanamo.libs.mysql.cj.jdbc.Driver");
        config.setInitializationFailTimeout(5_000);
        return new HikariDataSource(config);
    }

    private String jdbcUrl(String database) {
        StringBuilder url = new StringBuilder("jdbc:mysql://")
                .append(host)
                .append(':')
                .append(port)
                .append('/');
        if (database != null) {
            url.append(database);
        }
        url.append("?useSSL=false&allowPublicKeyRetrieval=true&characterEncoding=utf8&useUnicode=true&serverTimezone=UTC");
        return url.toString();
    }
}

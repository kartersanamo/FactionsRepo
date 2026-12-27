package com.kartersanamo.network;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import net.md_5.bungee.config.Configuration;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;

public final class NetworkDatabase {
    static final String DATABASE = "network";

    private static final String SCHEMA = """
            CREATE TABLE IF NOT EXISTS reboot_queue (
              server_name VARCHAR(32) NOT NULL,
              uuid CHAR(36) NOT NULL,
              PRIMARY KEY (server_name, uuid)
            );
            CREATE TABLE IF NOT EXISTS realm_cache (
              id TINYINT NOT NULL PRIMARY KEY,
              game VARCHAR(32) NOT NULL,
              theme VARCHAR(32) NOT NULL,
              version VARCHAR(16) NOT NULL,
              started_at BIGINT NOT NULL,
              grace_ends_at BIGINT NOT NULL
            )
            """;

    private final NetworkPlugin plugin;
    private HikariDataSource serverPool;
    private HikariDataSource pool;
    private String host;
    private int port;
    private String username;
    private String password;
    private String prefix;
    private int poolSize;
    private String databaseName;

    public NetworkDatabase(NetworkPlugin plugin) {
        this.plugin = plugin;
    }

    public static int execute(Connection connection, String sql, Object... params) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, params);
            return statement.executeUpdate();
        }
    }

    private static void bind(PreparedStatement statement, Object... params) throws SQLException {
        if (params == null) {
            return;
        }
        for (int i = 0; i < params.length; i++) {
            statement.setObject(i + 1, params[i]);
        }
    }

    private static List<Map<String, Object>> readRows(ResultSet resultSet) throws SQLException {
        ResultSetMetaData meta = resultSet.getMetaData();
        int columns = meta.getColumnCount();
        List<Map<String, Object>> rows = new ArrayList<>();
        while (resultSet.next()) {
            Map<String, Object> row = new LinkedHashMap<>();
            for (int i = 1; i <= columns; i++) {
                row.put(meta.getColumnLabel(i), resultSet.getObject(i));
            }
            rows.add(row);
        }
        return rows;
    }

    public boolean connect() {
        Configuration config = plugin.config();
        host = config.getString("mysql.host", "localhost");
        port = config.getInt("mysql.port", 3306);
        username = config.getString("mysql.username", "root");
        password = config.getString("mysql.password", "");
        prefix = config.getString("mysql.database-prefix", "");
        poolSize = Math.max(1, Math.min(50, config.getInt("mysql.pool-size", 10)));
        if (prefix == null) {
            prefix = "";
        }
        databaseName = prefix + DATABASE;

        try {
            serverPool = createPool(null, 1);
            try (Connection connection = serverPool.getConnection();
                 Statement statement = connection.createStatement()) {
                statement.execute("SELECT 1");
                statement.execute("CREATE DATABASE IF NOT EXISTS `" + databaseName
                        + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
            }
            pool = createPool(databaseName, poolSize);
            try (Connection connection = pool.getConnection();
                 Statement statement = connection.createStatement()) {
                for (String sql : SCHEMA.split(";")) {
                    String trimmed = sql.trim();
                    if (!trimmed.isEmpty()) {
                        statement.execute(trimmed);
                    }
                }
            }
            plugin.getLogger().info("Connected to MySQL at " + host + ":" + port);
            return true;
        } catch (Exception exception) {
            plugin.getLogger().log(Level.SEVERE,
                    "MySQL connection failed to " + host + ":" + port
                            + ". Check plugins/Network/config.yml credentials.",
                    exception);
            close();
            return false;
        }
    }

    public void close() {
        if (pool != null) {
            pool.close();
            pool = null;
        }
        if (serverPool != null) {
            serverPool.close();
            serverPool = null;
        }
    }

    public int execute(String sql, Object... params) {
        if (pool == null) {
            return -1;
        }
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, params);
            return statement.executeUpdate();
        } catch (SQLException exception) {
            plugin.getLogger().log(Level.SEVERE, "Execute failed: " + sql, exception);
            return -1;
        }
    }

    public List<Map<String, Object>> query(String sql, Object... params) {
        if (pool == null) {
            return List.of();
        }
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, params);
            try (ResultSet resultSet = statement.executeQuery()) {
                return readRows(resultSet);
            }
        } catch (SQLException exception) {
            plugin.getLogger().log(Level.SEVERE, "Query failed: " + sql, exception);
            return List.of();
        }
    }

    public boolean transaction(SqlWork work) {
        if (pool == null || work == null) {
            return false;
        }
        try (Connection connection = pool.getConnection()) {
            boolean previous = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                work.run(connection);
                connection.commit();
                return true;
            } catch (Exception exception) {
                connection.rollback();
                plugin.getLogger().log(Level.SEVERE, "Transaction failed", exception);
                return false;
            } finally {
                connection.setAutoCommit(previous);
            }
        } catch (SQLException exception) {
            plugin.getLogger().log(Level.SEVERE, "Could not start transaction", exception);
            return false;
        }
    }

    private HikariDataSource createPool(String database, int size) {
        HikariConfig config = new HikariConfig();
        config.setPoolName(database == null ? "Network-Server" : "Network-" + database);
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

    @FunctionalInterface
    public interface SqlWork {
        void run(Connection connection) throws Exception;
    }
}

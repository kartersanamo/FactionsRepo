package com.kartersanamo.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * Query helper bound to one transaction connection.
 */
public final class DatabaseSession {

    private final Connection connection;

    DatabaseSession(Connection connection) {
        this.connection = connection;
    }

    public int execute(String sql, Object... params) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            DatabaseManager.bind(statement, params);
            return statement.executeUpdate();
        }
    }

    public List<Map<String, Object>> query(String sql, Object... params) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            DatabaseManager.bind(statement, params);
            try (ResultSet resultSet = statement.executeQuery()) {
                return DatabaseManager.readRows(resultSet);
            }
        }
    }
}

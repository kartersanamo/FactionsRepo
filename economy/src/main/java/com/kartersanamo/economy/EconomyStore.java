package com.kartersanamo.economy;

import com.kartersanamo.database.Database;
import com.kartersanamo.database.DatabaseSession;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

final class EconomyStore {

    static final String DATABASE = "economy";

    private static final String SCHEMA = """
            CREATE TABLE IF NOT EXISTS accounts (
              uuid CHAR(36) NOT NULL PRIMARY KEY,
              name VARCHAR(32) NOT NULL,
              balance BIGINT NOT NULL DEFAULT 0,
              updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
            );
            CREATE TABLE IF NOT EXISTS logs (
              id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
              uuid CHAR(36) NOT NULL,
              name VARCHAR(32) NOT NULL,
              type VARCHAR(16) NOT NULL,
              amount BIGINT NOT NULL,
              balance_after BIGINT NOT NULL,
              reason VARCHAR(64) NOT NULL,
              created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
              INDEX idx_uuid (uuid),
              INDEX idx_created (created_at)
            )
            """;

    private final Map<UUID, Long> balances = new ConcurrentHashMap<>();
    private final Map<UUID, String> names = new ConcurrentHashMap<>();

    private static String cleanReason(String reason) {
        if (reason == null || reason.isBlank()) {
            return "unspecified";
        }
        String trimmed = reason.trim();
        return trimmed.length() > 64 ? trimmed.substring(0, 64) : trimmed;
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

    boolean setup() {
        return Database.create(DATABASE, SCHEMA);
    }

    long startingBalance() {
        return Math.max(0L, EconomyPlugin.config().getLong("starting-balance", 0L));
    }

    void ensureAccount(UUID uuid, String name) {
        if (uuid == null) {
            return;
        }
        String playerName = name == null || name.isBlank() ? uuid.toString() : name;
        names.put(uuid, playerName);

        List<Map<String, Object>> rows = Database.query(
                DATABASE,
                "SELECT balance, name FROM accounts WHERE uuid = ?",
                uuid.toString()
        );
        if (!rows.isEmpty()) {
            balances.put(uuid, asLong(rows.getFirst().get("balance")));
            Database.execute(DATABASE, "UPDATE accounts SET name = ? WHERE uuid = ?", playerName, uuid.toString());
            return;
        }

        long start = startingBalance();
        boolean created = Database.transaction(DATABASE, session -> {
            session.execute(
                    "INSERT INTO accounts (uuid, name, balance) VALUES (?, ?, ?)",
                    uuid.toString(),
                    playerName,
                    start
            );
            if (start > 0L) {
                session.execute(
                        """
                                INSERT INTO logs (uuid, name, type, amount, balance_after, reason)
                                VALUES (?, ?, ?, ?, ?, ?)
                                """,
                        uuid.toString(),
                        playerName,
                        "ADD",
                        start,
                        start,
                        "starting balance"
                );
            }
        });
        if (created) {
            balances.put(uuid, start);
        }
    }

    UUID resolveUuid(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }

        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.getName().equalsIgnoreCase(name)) {
                return player.getUniqueId();
            }
        }

        for (Map.Entry<UUID, String> entry : names.entrySet()) {
            if (entry.getValue() != null && entry.getValue().equalsIgnoreCase(name)) {
                return entry.getKey();
            }
        }

        List<Map<String, Object>> rows = Database.query(
                DATABASE,
                "SELECT uuid FROM accounts WHERE LOWER(name) = LOWER(?) LIMIT 1",
                name
        );
        if (!rows.isEmpty() && rows.getFirst().get("uuid") != null) {
            try {
                return UUID.fromString(rows.getFirst().get("uuid").toString());
            } catch (IllegalArgumentException ignored) {
            }
        }

        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(name);
        if (offlinePlayer != null && (offlinePlayer.isOnline() || offlinePlayer.hasPlayedBefore())) {
            return offlinePlayer.getUniqueId();
        }
        return null;
    }

    String resolveName(UUID uuid) {
        if (uuid == null) {
            return "Unknown";
        }
        Player online = Bukkit.getPlayer(uuid);
        if (online != null) {
            return online.getName();
        }
        String cached = names.get(uuid);
        if (cached != null && !cached.isBlank()) {
            return cached;
        }
        List<Map<String, Object>> rows = Database.query(
                DATABASE,
                "SELECT name FROM accounts WHERE uuid = ? LIMIT 1",
                uuid.toString()
        );
        if (!rows.isEmpty() && rows.getFirst().get("name") != null) {
            return rows.getFirst().get("name").toString();
        }
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(uuid);
        if (offlinePlayer.getName() != null) {
            return offlinePlayer.getName();
        }
        return uuid.toString();
    }

    List<EconomyAccount> top(int limit) {
        int size = Math.max(1, limit);
        List<Map<String, Object>> rows = Database.query(
                DATABASE,
                """
                        SELECT uuid, name, balance
                        FROM accounts
                        WHERE balance > 0
                        ORDER BY balance DESC, name ASC
                        LIMIT ?
                        """,
                size
        );

        List<EconomyAccount> accounts = new ArrayList<>(rows.size());
        for (Map<String, Object> row : rows) {
            String rawUuid = asString(row.get("uuid"));
            if (rawUuid.isBlank()) {
                continue;
            }
            try {
                UUID uuid = UUID.fromString(rawUuid);
                String name = asString(row.get("name"));
                if (name.isBlank()) {
                    name = resolveName(uuid);
                }
                accounts.add(new EconomyAccount(uuid, name, asLong(row.get("balance"))));
            } catch (IllegalArgumentException ignored) {
            }
        }
        return accounts;
    }

    long getBalance(UUID uuid) {
        if (uuid == null) {
            return 0L;
        }
        Long cached = balances.get(uuid);
        if (cached != null) {
            return cached;
        }
        ensureAccount(uuid, names.getOrDefault(uuid, uuid.toString()));
        return balances.getOrDefault(uuid, 0L);
    }

    boolean add(UUID uuid, String name, long amount, String reason) {
        if (uuid == null || amount <= 0L) {
            return false;
        }
        ensureAccount(uuid, name);
        return change(uuid, name, amount, "ADD", reason, false);
    }

    boolean remove(UUID uuid, String name, long amount, String reason) {
        if (uuid == null || amount <= 0L) {
            return false;
        }
        ensureAccount(uuid, name);
        return change(uuid, name, amount, "REMOVE", reason, true);
    }

    boolean set(UUID uuid, String name, long amount, String reason) {
        if (uuid == null || amount < 0L) {
            return false;
        }
        ensureAccount(uuid, name);

        String playerName = name == null || name.isBlank()
                ? names.getOrDefault(uuid, uuid.toString())
                : name;
        names.put(uuid, playerName);

        boolean success = Database.transaction(DATABASE, session -> {
            session.execute(
                    "UPDATE accounts SET balance = ?, name = ? WHERE uuid = ?",
                    amount,
                    playerName,
                    uuid.toString()
            );
            long balanceAfter = readBalance(session, uuid);
            if (balanceAfter != amount) {
                throw new IllegalStateException("Balance set failed");
            }
            insertLog(session, uuid, playerName, "SET", amount, balanceAfter, reason);
            balances.put(uuid, balanceAfter);
        });

        if (!success) {
            balances.remove(uuid);
        }
        return success;
    }

    private static long readBalance(DatabaseSession session, UUID uuid) throws Exception {
        List<Map<String, Object>> rows = session.query(
                "SELECT balance FROM accounts WHERE uuid = ?",
                uuid.toString()
        );
        if (rows.isEmpty()) {
            throw new IllegalStateException("Account missing after update");
        }
        return asLong(rows.getFirst().get("balance"));
    }

    private static void insertLog(
            DatabaseSession session,
            UUID uuid,
            String name,
            String type,
            long amount,
            long balanceAfter,
            String reason
    ) throws Exception {
        session.execute(
                """
                        INSERT INTO logs (uuid, name, type, amount, balance_after, reason)
                        VALUES (?, ?, ?, ?, ?, ?)
                        """,
                uuid.toString(),
                name,
                type,
                amount,
                balanceAfter,
                cleanReason(reason)
        );
    }

    boolean pay(UUID fromUuid, String fromName, UUID toUuid, String toName, long amount) {
        if (fromUuid == null || toUuid == null || amount <= 0L || fromUuid.equals(toUuid)) {
            return false;
        }
        ensureAccount(fromUuid, fromName);
        ensureAccount(toUuid, toName);

        String senderName = fromName == null || fromName.isBlank()
                ? names.getOrDefault(fromUuid, fromUuid.toString())
                : fromName;
        String receiverName = toName == null || toName.isBlank()
                ? names.getOrDefault(toUuid, toUuid.toString())
                : toName;

        boolean success = Database.transaction(DATABASE, session -> {
            int withdrawn = session.execute(
                    "UPDATE accounts SET balance = balance - ?, name = ? WHERE uuid = ? AND balance >= ?",
                    amount,
                    senderName,
                    fromUuid.toString(),
                    amount
            );
            if (withdrawn != 1) {
                throw new IllegalStateException("Sender cannot afford payment");
            }

            int deposited = session.execute(
                    "UPDATE accounts SET balance = balance + ?, name = ? WHERE uuid = ?",
                    amount,
                    receiverName,
                    toUuid.toString()
            );
            if (deposited != 1) {
                throw new IllegalStateException("Receiver account missing");
            }

            long senderBalance = readBalance(session, fromUuid);
            long receiverBalance = readBalance(session, toUuid);
            insertLog(session, fromUuid, senderName, "REMOVE", amount, senderBalance, "pay to " + receiverName);
            insertLog(session, toUuid, receiverName, "ADD", amount, receiverBalance, "pay from " + senderName);
            balances.put(fromUuid, senderBalance);
            balances.put(toUuid, receiverBalance);
        });

        if (!success) {
            balances.remove(fromUuid);
            balances.remove(toUuid);
        }
        return success;
    }

    List<EconomyLog> logs(UUID uuid) {
        List<Map<String, Object>> rows;
        if (uuid == null) {
            rows = Database.query(
                    DATABASE,
                    """
                            SELECT id, uuid, name, type, amount, balance_after, reason, created_at
                            FROM logs
                            ORDER BY created_at DESC, id DESC
                            """
            );
        } else {
            rows = Database.query(
                    DATABASE,
                    """
                            SELECT id, uuid, name, type, amount, balance_after, reason, created_at
                            FROM logs
                            WHERE uuid = ?
                            ORDER BY created_at DESC, id DESC
                            """,
                    uuid.toString()
            );
        }

        List<EconomyLog> logs = new ArrayList<>(rows.size());
        for (Map<String, Object> row : rows) {
            logs.add(new EconomyLog(
                    asLong(row.get("id")),
                    asString(row.get("uuid")),
                    asString(row.get("name")),
                    asString(row.get("type")),
                    asLong(row.get("amount")),
                    asLong(row.get("balance_after")),
                    asString(row.get("reason")),
                    row.get("created_at")
            ));
        }
        return logs;
    }

    private boolean change(UUID uuid, String name, long amount, String type, String reason, boolean withdraw) {
        String playerName = name == null || name.isBlank()
                ? names.getOrDefault(uuid, uuid.toString())
                : name;
        names.put(uuid, playerName);
        String cleanReason = cleanReason(reason);

        boolean success = Database.transaction(DATABASE, session -> {
            int updated;
            if (withdraw) {
                updated = session.execute(
                        "UPDATE accounts SET balance = balance - ?, name = ? WHERE uuid = ? AND balance >= ?",
                        amount,
                        playerName,
                        uuid.toString(),
                        amount
                );
            } else {
                updated = session.execute(
                        "UPDATE accounts SET balance = balance + ?, name = ? WHERE uuid = ?",
                        amount,
                        playerName,
                        uuid.toString()
                );
            }
            if (updated != 1) {
                throw new IllegalStateException("Balance update failed");
            }

            List<Map<String, Object>> rows = session.query(
                    "SELECT balance FROM accounts WHERE uuid = ?",
                    uuid.toString()
            );
            if (rows.isEmpty()) {
                throw new IllegalStateException("Account missing after update");
            }
            long balanceAfter = asLong(rows.getFirst().get("balance"));
            session.execute(
                    """
                            INSERT INTO logs (uuid, name, type, amount, balance_after, reason)
                            VALUES (?, ?, ?, ?, ?, ?)
                            """,
                    uuid.toString(),
                    playerName,
                    type,
                    amount,
                    balanceAfter,
                    cleanReason
            );
            balances.put(uuid, balanceAfter);
        });

        if (!success) {
            balances.remove(uuid);
        }
        return success;
    }
}

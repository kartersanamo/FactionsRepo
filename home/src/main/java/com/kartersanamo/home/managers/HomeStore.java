package com.kartersanamo.home.managers;

import com.kartersanamo.core.config.YamlFile;
import com.kartersanamo.core.util.LocationUtil;
import com.kartersanamo.database.Database;
import com.kartersanamo.home.models.Home;
import org.bukkit.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.util.*;
import java.util.logging.Level;

final class HomeStore {
    static final String DATABASE = "home";

    private static final String SCHEMA = """
            CREATE TABLE IF NOT EXISTS homes (
              owner_uuid CHAR(36) NOT NULL,
              home_id VARCHAR(32) NOT NULL,
              display_name VARCHAR(64) NOT NULL,
              material VARCHAR(32) NOT NULL,
              lore TEXT NOT NULL,
              world VARCHAR(64) NOT NULL,
              x DOUBLE NOT NULL,
              y DOUBLE NOT NULL,
              z DOUBLE NOT NULL,
              yaw FLOAT NOT NULL,
              pitch FLOAT NOT NULL,
              created_at BIGINT NOT NULL,
              last_used_at BIGINT NOT NULL,
              PRIMARY KEY (owner_uuid, home_id),
              INDEX idx_owner (owner_uuid)
            )
            """;

    private final Plugin plugin;

    HomeStore(Plugin plugin) {
        this.plugin = plugin;
    }

    private static String joinLore(List<String> lore) {
        if (lore == null || lore.isEmpty()) {
            return "";
        }
        return String.join("\n", lore);
    }

    private static List<String> splitLore(String lore) {
        if (lore == null || lore.isEmpty()) {
            return new ArrayList<>();
        }
        return new ArrayList<>(Arrays.asList(lore.split("\n", -1)));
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

    private static String asString(Object value) {
        return value == null ? "" : value.toString();
    }

    private static long asLong(Object value) {
        return value instanceof Number number ? number.longValue() : 0L;
    }

    private static double asDouble(Object value) {
        return value instanceof Number number ? number.doubleValue() : 0D;
    }

    boolean setup() {
        if (!Database.create(DATABASE, SCHEMA)) {
            return false;
        }
        migrateYamlIfNeeded();
        return true;
    }

    Set<UUID> knownOwners() {
        Set<UUID> ownerIds = new HashSet<>();
        for (Map<String, Object> row : Database.query(DATABASE, "SELECT DISTINCT owner_uuid FROM homes")) {
            UUID uuid = parseUuid(row.get("owner_uuid"));
            if (uuid != null) {
                ownerIds.add(uuid);
            }
        }
        return ownerIds;
    }

    Map<String, Home> load(UUID uuid) {
        Map<String, Home> playerHomes = new HashMap<>();
        OfflinePlayer owner = plugin.getServer().getOfflinePlayer(uuid);
        for (Map<String, Object> row : Database.query(
                DATABASE,
                "SELECT home_id, display_name, material, lore, world, x, y, z, yaw, pitch, created_at, last_used_at FROM homes WHERE owner_uuid = ?",
                uuid.toString()
        )) {
            Home home = fromRow(owner, row);
            if (home != null) {
                playerHomes.put(home.getId(), home);
            }
        }
        return playerHomes;
    }

    void save(UUID uuid, Map<String, Home> playerHomes) {
        boolean saved = Database.transaction(DATABASE, session -> {
            session.execute("DELETE FROM homes WHERE owner_uuid = ?", uuid.toString());
            if (playerHomes == null) {
                return;
            }
            for (Home home : playerHomes.values()) {
                Location location = home.getLocation();
                if (location == null || location.getWorld() == null) {
                    continue;
                }
                session.execute(
                        """
                                INSERT INTO homes (
                                  owner_uuid, home_id, display_name, material, lore, world, x, y, z, yaw, pitch, created_at, last_used_at
                                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                                """,
                        uuid.toString(),
                        home.getId(),
                        home.getDisplayName(),
                        home.getMaterial().name(),
                        joinLore(home.getLore()),
                        location.getWorld().getName(),
                        location.getX(),
                        location.getY(),
                        location.getZ(),
                        location.getYaw(),
                        location.getPitch(),
                        home.getCreatedAt(),
                        home.getLastUsedAt()
                );
            }
        });
        if (!saved) {
            plugin.getLogger().severe("Failed to save homes for " + uuid);
        }
    }

    private void migrateYamlIfNeeded() {
        File homesDir = new File(plugin.getDataFolder(), "homes");
        File[] files = homesDir.listFiles((dir, name) -> name.toLowerCase().endsWith(".yml"));
        if (files == null || files.length == 0) {
            return;
        }
        if (!Database.query(DATABASE, "SELECT owner_uuid FROM homes LIMIT 1").isEmpty()) {
            return;
        }

        int imported = 0;
        for (File file : files) {
            String name = file.getName().substring(0, file.getName().length() - 4);
            UUID uuid;
            try {
                uuid = UUID.fromString(name);
            } catch (IllegalArgumentException ignored) {
                continue;
            }
            Map<String, Home> playerHomes = loadYaml(uuid);
            if (!playerHomes.isEmpty()) {
                save(uuid, playerHomes);
                imported += playerHomes.size();
            }
        }

        File migrated = new File(plugin.getDataFolder(), "homes.migrated");
        if (homesDir.renameTo(migrated)) {
            plugin.getLogger().info("Imported " + imported + " homes from YAML into the database.");
        } else {
            plugin.getLogger().warning("Imported homes from YAML, but could not rename the homes folder.");
        }
    }

    private Map<String, Home> loadYaml(UUID uuid) {
        Map<String, Home> playerHomes = new HashMap<>();
        File file = new File(plugin.getDataFolder(), "homes/" + uuid + ".yml");
        if (!file.exists()) {
            return playerHomes;
        }
        YamlFile yaml = new YamlFile(plugin, "homes/" + uuid + ".yml");
        ConfigurationSection section = yaml.raw().getConfigurationSection("homes");
        if (section == null) {
            return playerHomes;
        }

        OfflinePlayer owner = plugin.getServer().getOfflinePlayer(uuid);
        for (String homeId : section.getKeys(false)) {
            ConfigurationSection homeSection = section.getConfigurationSection(homeId);
            if (homeSection == null) {
                continue;
            }
            Location location = LocationUtil.fromConfig(homeSection, "location");
            if (location == null) {
                continue;
            }
            Material material;
            try {
                material = Material.valueOf(homeSection.getString("material", "CHEST").toUpperCase());
            } catch (IllegalArgumentException exception) {
                material = Material.CHEST;
            }
            playerHomes.put(homeId, new Home(
                    homeId,
                    owner,
                    homeSection.getString("display-name", homeId),
                    homeSection.getStringList("lore"),
                    material,
                    location,
                    homeSection.getLong("created-at"),
                    homeSection.getLong("last-used-at")
            ));
        }
        return playerHomes;
    }

    private Home fromRow(OfflinePlayer owner, Map<String, Object> row) {
        String worldName = asString(row.get("world"));
        World world = Bukkit.getWorld(worldName);
        if (world == null) {
            plugin.getLogger().log(Level.WARNING, "Skipping home in unloaded world " + worldName);
            return null;
        }
        Material material;
        try {
            material = Material.valueOf(asString(row.get("material")).toUpperCase());
        } catch (IllegalArgumentException exception) {
            material = Material.CHEST;
        }
        return new Home(
                asString(row.get("home_id")),
                owner,
                asString(row.get("display_name")),
                splitLore(asString(row.get("lore"))),
                material,
                new Location(
                        world,
                        asDouble(row.get("x")),
                        asDouble(row.get("y")),
                        asDouble(row.get("z")),
                        (float) asDouble(row.get("yaw")),
                        (float) asDouble(row.get("pitch"))
                ),
                asLong(row.get("created_at")),
                asLong(row.get("last_used_at"))
        );
    }
}

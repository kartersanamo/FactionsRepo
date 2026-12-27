package com.kartersanamo.faction.systems;

import com.kartersanamo.database.Database;
import com.kartersanamo.faction.model.Faction;
import com.kartersanamo.faction.model.FactionPlayer;
import com.kartersanamo.faction.model.FactionRole;
import com.kartersanamo.faction.model.NamedLocation;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.*;
import java.util.logging.Logger;

public class FactionStorage {
    static final String DATABASE = "faction";

    private static final String SCHEMA = """
            CREATE TABLE IF NOT EXISTS factions (
              id CHAR(36) NOT NULL PRIMARY KEY,
              name VARCHAR(32) NOT NULL,
              description TEXT NOT NULL,
              rules TEXT NOT NULL,
              power INT NOT NULL,
              max_power INT NOT NULL,
              power_boost INT NOT NULL,
              points DOUBLE NOT NULL,
              pvp_points DOUBLE NOT NULL,
              expedition_points DOUBLE NOT NULL,
              tnt INT NOT NULL,
              strikes INT NOT NULL,
              max_vaults INT NOT NULL,
              money DOUBLE NOT NULL,
              open TINYINT(1) NOT NULL,
              peaceful TINYINT(1) NOT NULL,
              permanent TINYINT(1) NOT NULL,
              grace_period TINYINT(1) NOT NULL,
              shield_start_hour INT NOT NULL,
              shield_set_at BIGINT NOT NULL,
              default_rank VARCHAR(16) NOT NULL,
              creation_date BIGINT NOT NULL,
              base_claim_key VARCHAR(64) NULL,
              core_location VARCHAR(128) NULL,
              core_placed_at BIGINT NOT NULL,
              core_raid_cooldown BIGINT NOT NULL,
              home VARCHAR(128) NULL
            );
            CREATE TABLE IF NOT EXISTS faction_members (
              faction_id CHAR(36) NOT NULL,
              uuid CHAR(36) NOT NULL,
              name VARCHAR(32) NOT NULL,
              role VARCHAR(16) NOT NULL,
              title VARCHAR(64) NOT NULL,
              PRIMARY KEY (faction_id, uuid),
              INDEX idx_member_uuid (uuid)
            );
            CREATE TABLE IF NOT EXISTS faction_claims (
              claim_key VARCHAR(64) NOT NULL PRIMARY KEY,
              faction_id CHAR(36) NOT NULL,
              INDEX idx_claim_faction (faction_id)
            );
            CREATE TABLE IF NOT EXISTS faction_warps (
              faction_id CHAR(36) NOT NULL,
              name VARCHAR(32) NOT NULL,
              location VARCHAR(128) NOT NULL,
              PRIMARY KEY (faction_id, name)
            );
            CREATE TABLE IF NOT EXISTS faction_relations (
              faction_id CHAR(36) NOT NULL,
              other_id CHAR(36) NOT NULL,
              type VARCHAR(8) NOT NULL,
              PRIMARY KEY (faction_id, other_id, type)
            );
            CREATE TABLE IF NOT EXISTS faction_bans (
              faction_id CHAR(36) NOT NULL,
              uuid CHAR(36) NOT NULL,
              PRIMARY KEY (faction_id, uuid)
            );
            CREATE TABLE IF NOT EXISTS faction_invites (
              player_uuid CHAR(36) NOT NULL,
              faction_id CHAR(36) NOT NULL,
              alt TINYINT(1) NOT NULL,
              PRIMARY KEY (player_uuid, faction_id, alt)
            )
            """;

    private final File dataFolder;
    private final Logger logger;

    public FactionStorage(File dataFolder, Logger logger) {
        this.dataFolder = dataFolder;
        this.logger = logger;
    }

    private static void insertRelations(
            com.kartersanamo.database.DatabaseSession session,
            UUID factionId,
            Set<UUID> otherIds,
            String type
    ) throws Exception {
        if (otherIds == null) {
            return;
        }
        for (UUID otherId : otherIds) {
            session.execute(
                    "INSERT INTO faction_relations (faction_id, other_id, type) VALUES (?, ?, ?)",
                    factionId.toString(),
                    otherId.toString(),
                    type
            );
        }
    }

    private static void insertInvites(
            com.kartersanamo.database.DatabaseSession session,
            Map<UUID, Set<UUID>> invites,
            boolean alt
    ) throws Exception {
        for (Map.Entry<UUID, Set<UUID>> entry : invites.entrySet()) {
            for (UUID factionId : entry.getValue()) {
                session.execute(
                        "INSERT INTO faction_invites (player_uuid, faction_id, alt) VALUES (?, ?, ?)",
                        entry.getKey().toString(),
                        factionId.toString(),
                        alt ? 1 : 0
                );
            }
        }
    }

    private static void readYamlInvites(ConfigurationSection section, Map<UUID, Set<UUID>> invites) {
        if (section == null) {
            return;
        }
        for (String playerIdText : section.getKeys(false)) {
            UUID playerId = parseUuid(playerIdText);
            if (playerId == null) {
                continue;
            }
            Set<UUID> factionIds = new HashSet<>();
            for (String factionIdText : section.getStringList(playerIdText)) {
                UUID factionId = parseUuid(factionIdText);
                if (factionId != null) {
                    factionIds.add(factionId);
                }
            }
            invites.put(playerId, factionIds);
        }
    }

    private static Set<UUID> readUuidSet(List<String> raw) {
        Set<UUID> result = new HashSet<>();
        if (raw == null) {
            return result;
        }
        for (String text : raw) {
            UUID id = parseUuid(text);
            if (id != null) {
                result.add(id);
            }
        }
        return result;
    }

    private static NamedLocation parseLocation(Object raw) {
        String text = nullableString(raw);
        if (text == null || text.isEmpty()) {
            return null;
        }
        try {
            return NamedLocation.fromString(text);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private static UUID parseUuid(Object raw) {
        String text = nullableString(raw);
        if (text == null) {
            return null;
        }
        try {
            return UUID.fromString(text);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private static String nullableString(Object value) {
        if (value == null) {
            return null;
        }
        String text = value.toString();
        return text.isBlank() ? null : text;
    }

    private static String asString(Object value, String fallback) {
        return value == null ? fallback : value.toString();
    }

    private static FactionRole parseRole(String raw) {
        try {
            return FactionRole.valueOf(raw);
        } catch (IllegalArgumentException exception) {
            return FactionRole.MEMBER;
        }
    }

    private static int asInt(Object value, int fallback) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        return fallback;
    }

    private static long asLong(Object value, long fallback) {
        if (value instanceof Number number) {
            return number.longValue();
        }
        return fallback;
    }

    private static double asDouble(Object value, double fallback) {
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        return fallback;
    }

    private static boolean asBool(Object value) {
        if (value instanceof Boolean bool) {
            return bool;
        }
        if (value instanceof Number number) {
            return number.intValue() != 0;
        }
        return false;
    }

    public boolean setup() {
        if (!Database.create(DATABASE, SCHEMA)) {
            return false;
        }
        ensureColumn("factions", "pvp_points", "DOUBLE NOT NULL DEFAULT 0");
        ensureColumn("factions", "expedition_points", "DOUBLE NOT NULL DEFAULT 0");
        ensureColumn("factions", "shield_start_hour", "INT NOT NULL DEFAULT -1");
        ensureColumn("factions", "shield_set_at", "BIGINT NOT NULL DEFAULT 0");
        migrateYamlIfNeeded();
        return true;
    }

    private void ensureColumn(String table, String column, String definition) {
        for (Map<String, Object> row : Database.query(DATABASE, "SHOW COLUMNS FROM " + table)) {
            String field = asString(row.get("Field"), asString(row.get("field"), ""));
            if (column.equalsIgnoreCase(field)) {
                return;
            }
        }
        if (Database.execute(DATABASE, "ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition) < 0) {
            logger.warning("Could not add " + table + "." + column);
        }
    }

    public LoadedData load() {
        Map<UUID, Faction> factions = new HashMap<>();
        Map<UUID, UUID> playerToFaction = new HashMap<>();
        Map<String, UUID> claims = new HashMap<>();
        Map<UUID, Set<UUID>> invites = new HashMap<>();
        Map<UUID, Set<UUID>> altInvites = new HashMap<>();

        Map<UUID, List<FactionPlayer>> membersByFaction = new HashMap<>();
        for (Map<String, Object> row : Database.query(DATABASE, "SELECT faction_id, uuid, name, role, title FROM faction_members")) {
            UUID factionId = parseUuid(row.get("faction_id"));
            UUID memberId = parseUuid(row.get("uuid"));
            if (factionId == null || memberId == null) {
                continue;
            }
            FactionPlayer member = new FactionPlayer(memberId, asString(row.get("name"), "Unknown"), parseRole(asString(row.get("role"), "MEMBER")));
            member.setTitle(asString(row.get("title"), ""));
            membersByFaction.computeIfAbsent(factionId, key -> new ArrayList<>()).add(member);
            playerToFaction.put(memberId, factionId);
        }

        Map<UUID, Set<String>> claimsByFaction = new HashMap<>();
        for (Map<String, Object> row : Database.query(DATABASE, "SELECT claim_key, faction_id FROM faction_claims")) {
            UUID factionId = parseUuid(row.get("faction_id"));
            String claimKey = asString(row.get("claim_key"), "");
            if (factionId == null || claimKey.isEmpty()) {
                continue;
            }
            claimsByFaction.computeIfAbsent(factionId, key -> new HashSet<>()).add(claimKey);
            claims.put(claimKey, factionId);
        }

        Map<UUID, Map<String, NamedLocation>> warpsByFaction = new HashMap<>();
        for (Map<String, Object> row : Database.query(DATABASE, "SELECT faction_id, name, location FROM faction_warps")) {
            UUID factionId = parseUuid(row.get("faction_id"));
            String name = asString(row.get("name"), "");
            NamedLocation location = parseLocation(row.get("location"));
            if (factionId == null || name.isEmpty() || location == null) {
                continue;
            }
            warpsByFaction.computeIfAbsent(factionId, key -> new HashMap<>()).put(name.toLowerCase(), location);
        }

        Map<UUID, Set<UUID>> allies = new HashMap<>();
        Map<UUID, Set<UUID>> enemies = new HashMap<>();
        Map<UUID, Set<UUID>> truces = new HashMap<>();
        for (Map<String, Object> row : Database.query(DATABASE, "SELECT faction_id, other_id, type FROM faction_relations")) {
            UUID factionId = parseUuid(row.get("faction_id"));
            UUID otherId = parseUuid(row.get("other_id"));
            if (factionId == null || otherId == null) {
                continue;
            }
            String type = asString(row.get("type"), "");
            if ("ALLY".equals(type)) {
                allies.computeIfAbsent(factionId, key -> new HashSet<>()).add(otherId);
            } else if ("ENEMY".equals(type)) {
                enemies.computeIfAbsent(factionId, key -> new HashSet<>()).add(otherId);
            } else if ("TRUCE".equals(type)) {
                truces.computeIfAbsent(factionId, key -> new HashSet<>()).add(otherId);
            }
        }

        Map<UUID, Set<UUID>> bansByFaction = new HashMap<>();
        for (Map<String, Object> row : Database.query(DATABASE, "SELECT faction_id, uuid FROM faction_bans")) {
            UUID factionId = parseUuid(row.get("faction_id"));
            UUID bannedId = parseUuid(row.get("uuid"));
            if (factionId == null || bannedId == null) {
                continue;
            }
            bansByFaction.computeIfAbsent(factionId, key -> new HashSet<>()).add(bannedId);
        }

        for (Map<String, Object> row : Database.query(DATABASE, "SELECT * FROM factions")) {
            UUID factionId = parseUuid(row.get("id"));
            if (factionId == null) {
                continue;
            }
            List<FactionPlayer> members = membersByFaction.getOrDefault(factionId, List.of());
            FactionPlayer leader = null;
            for (FactionPlayer member : members) {
                if (member.getRole() == FactionRole.LEADER) {
                    leader = member;
                    break;
                }
            }
            if (leader == null && !members.isEmpty()) {
                leader = members.get(0);
                leader.setRole(FactionRole.LEADER);
            }
            if (leader == null) {
                logger.warning("Skipping faction " + factionId + ": no members");
                continue;
            }

            Faction faction = new Faction(factionId, leader, asString(row.get("name"), "Unknown"));
            faction.getMembers().clear();
            faction.getMembers().addAll(members);
            faction.setLeader(leader);
            faction.setDescription(asString(row.get("description"), ""));
            faction.setRules(asString(row.get("rules"), ""));
            faction.setPower(asInt(row.get("power"), faction.getPower()));
            faction.setMaxPower(asInt(row.get("max_power"), faction.getMaxPower()));
            faction.setPowerBoost(asInt(row.get("power_boost"), 0));
            faction.setPoints(asDouble(row.get("points"), 0D));
            faction.setPvpPoints(asDouble(row.get("pvp_points"), 0D));
            faction.setExpeditionPoints(asDouble(row.get("expedition_points"), 0D));
            faction.setTnt(asInt(row.get("tnt"), 0));
            faction.setStrikes(asInt(row.get("strikes"), 0));
            faction.setMaxVaults(asInt(row.get("max_vaults"), faction.getMaxVaults()));
            faction.setMoney(asDouble(row.get("money"), 0D));
            faction.setOpen(asBool(row.get("open")));
            faction.setPeaceful(asBool(row.get("peaceful")));
            faction.setPermanent(asBool(row.get("permanent")));
            faction.setGrace(asBool(row.get("grace_period")));
            faction.setShieldStartHour(asInt(row.get("shield_start_hour"), -1));
            faction.setShieldSetAt(asLong(row.get("shield_set_at"), 0L));
            faction.setDefaultRank(parseRole(asString(row.get("default_rank"), "MEMBER")));
            faction.setCreationDate(new Date(asLong(row.get("creation_date"), System.currentTimeMillis())));
            faction.setAllyIds(allies.getOrDefault(factionId, new HashSet<>()));
            faction.setEnemyIds(enemies.getOrDefault(factionId, new HashSet<>()));
            faction.setTruceIds(truces.getOrDefault(factionId, new HashSet<>()));
            faction.setBanned(bansByFaction.getOrDefault(factionId, new HashSet<>()));
            faction.setBaseClaimKey(nullableString(row.get("base_claim_key")));
            faction.setCoreRaidCooldown(asLong(row.get("core_raid_cooldown"), 0L));
            faction.setCorePlacedAt(asLong(row.get("core_placed_at"), 0L));
            faction.setCoreLocation(parseLocation(row.get("core_location")));
            faction.setHome(parseLocation(row.get("home")));
            faction.setWarps(warpsByFaction.getOrDefault(factionId, new HashMap<>()));
            faction.setClaims(claimsByFaction.getOrDefault(factionId, new HashSet<>()));
            faction.recalculatePower();
            factions.put(factionId, faction);
        }

        for (Map<String, Object> row : Database.query(DATABASE, "SELECT player_uuid, faction_id, alt FROM faction_invites")) {
            UUID playerId = parseUuid(row.get("player_uuid"));
            UUID factionId = parseUuid(row.get("faction_id"));
            if (playerId == null || factionId == null) {
                continue;
            }
            Map<UUID, Set<UUID>> target = asBool(row.get("alt")) ? altInvites : invites;
            target.computeIfAbsent(playerId, key -> new HashSet<>()).add(factionId);
        }

        return new LoadedData(factions, playerToFaction, claims, invites, altInvites);
    }

    public void save(
            Map<UUID, Faction> factions,
            Map<UUID, Set<UUID>> invites,
            Map<UUID, Set<UUID>> altInvites
    ) {
        boolean saved = Database.transaction(DATABASE, session -> {
            session.execute("DELETE FROM faction_invites");
            session.execute("DELETE FROM faction_bans");
            session.execute("DELETE FROM faction_relations");
            session.execute("DELETE FROM faction_warps");
            session.execute("DELETE FROM faction_claims");
            session.execute("DELETE FROM faction_members");
            session.execute("DELETE FROM factions");

            for (Faction faction : factions.values()) {
                session.execute(
                        """
                                INSERT INTO factions (
                                  id, name, description, rules, power, max_power, power_boost, points, pvp_points,
                                  expedition_points, tnt, strikes,
                                  max_vaults, money, open, peaceful, permanent, grace_period, shield_start_hour,
                                  shield_set_at, default_rank, creation_date,
                                  base_claim_key, core_location, core_placed_at, core_raid_cooldown, home
                                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                                """,
                        faction.getId().toString(),
                        faction.getName(),
                        faction.getDescription(),
                        faction.getRules(),
                        faction.getPower(),
                        faction.getMaxPower(),
                        faction.getPowerBoost(),
                        faction.getPoints(),
                        faction.getPvpPoints(),
                        faction.getExpeditionPoints(),
                        faction.getTnt(),
                        faction.getStrikes(),
                        faction.getMaxVaults(),
                        faction.getMoney(),
                        faction.isOpen() ? 1 : 0,
                        faction.isPeaceful() ? 1 : 0,
                        faction.isPermanent() ? 1 : 0,
                        faction.isGrace() ? 1 : 0,
                        faction.getShieldStartHour(),
                        faction.getShieldSetAt(),
                        faction.getDefaultRank().name(),
                        faction.getCreationDate().getTime(),
                        faction.getBaseClaimKey(),
                        faction.getCoreLocation() == null ? null : faction.getCoreLocation().serialize(),
                        faction.getCorePlacedAt(),
                        faction.getCoreRaidCooldown(),
                        faction.getHome() == null ? null : faction.getHome().serialize()
                );

                for (FactionPlayer member : faction.getMembers()) {
                    session.execute(
                            "INSERT INTO faction_members (faction_id, uuid, name, role, title) VALUES (?, ?, ?, ?, ?)",
                            faction.getId().toString(),
                            member.getUniqueId().toString(),
                            member.getName(),
                            member.getRole().name(),
                            member.getTitle() == null ? "" : member.getTitle()
                    );
                }
                for (String claimKey : faction.getClaims()) {
                    session.execute(
                            "INSERT INTO faction_claims (claim_key, faction_id) VALUES (?, ?)",
                            claimKey,
                            faction.getId().toString()
                    );
                }
                for (Map.Entry<String, NamedLocation> warp : faction.getWarps().entrySet()) {
                    session.execute(
                            "INSERT INTO faction_warps (faction_id, name, location) VALUES (?, ?, ?)",
                            faction.getId().toString(),
                            warp.getKey(),
                            warp.getValue().serialize()
                    );
                }
                insertRelations(session, faction.getId(), faction.getAllyIds(), "ALLY");
                insertRelations(session, faction.getId(), faction.getEnemyIds(), "ENEMY");
                insertRelations(session, faction.getId(), faction.getTruceIds(), "TRUCE");
                for (UUID bannedId : faction.getBanned()) {
                    session.execute(
                            "INSERT INTO faction_bans (faction_id, uuid) VALUES (?, ?)",
                            faction.getId().toString(),
                            bannedId.toString()
                    );
                }
            }

            insertInvites(session, invites, false);
            insertInvites(session, altInvites, true);
        });
        if (!saved) {
            logger.severe("Failed to save factions to the database.");
        }
    }

    private void migrateYamlIfNeeded() {
        File yamlFile = new File(dataFolder, "factions.yml");
        if (!yamlFile.exists()) {
            return;
        }
        List<Map<String, Object>> existing = Database.query(DATABASE, "SELECT id FROM factions LIMIT 1");
        if (!existing.isEmpty()) {
            return;
        }

        LoadedData data = loadYaml(yamlFile);
        if (data.factions().isEmpty() && data.invites().isEmpty() && data.altInvites().isEmpty()) {
            return;
        }
        save(data.factions(), data.invites(), data.altInvites());
        File migrated = new File(dataFolder, "factions.yml.migrated");
        if (!yamlFile.renameTo(migrated)) {
            logger.warning("Imported factions.yml into the database, but could not rename the YAML file.");
        } else {
            logger.info("Imported factions.yml into the database.");
        }
    }

    private LoadedData loadYaml(File yamlFile) {
        Map<UUID, Faction> factions = new HashMap<>();
        Map<UUID, UUID> playerToFaction = new HashMap<>();
        Map<String, UUID> claims = new HashMap<>();
        Map<UUID, Set<UUID>> invites = new HashMap<>();
        Map<UUID, Set<UUID>> altInvites = new HashMap<>();

        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(yamlFile);
        ConfigurationSection factionsSection = yaml.getConfigurationSection("factions");
        if (factionsSection != null) {
            for (String factionIdText : factionsSection.getKeys(false)) {
                UUID factionId = parseUuid(factionIdText);
                ConfigurationSection section = factionsSection.getConfigurationSection(factionIdText);
                if (factionId == null || section == null) {
                    continue;
                }

                ConfigurationSection membersSection = section.getConfigurationSection("members");
                List<FactionPlayer> members = new ArrayList<>();
                FactionPlayer leader = null;
                if (membersSection != null) {
                    for (String memberIdText : membersSection.getKeys(false)) {
                        UUID memberId = parseUuid(memberIdText);
                        ConfigurationSection memberSection = membersSection.getConfigurationSection(memberIdText);
                        if (memberId == null || memberSection == null) {
                            continue;
                        }
                        FactionPlayer member = new FactionPlayer(
                                memberId,
                                memberSection.getString("name", "Unknown"),
                                parseRole(memberSection.getString("role", "MEMBER"))
                        );
                        member.setTitle(memberSection.getString("title", ""));
                        members.add(member);
                        playerToFaction.put(memberId, factionId);
                        if (member.getRole() == FactionRole.LEADER) {
                            leader = member;
                        }
                    }
                }

                if (leader == null && !members.isEmpty()) {
                    leader = members.get(0);
                    leader.setRole(FactionRole.LEADER);
                }
                if (leader == null) {
                    logger.warning("Skipping faction " + factionIdText + ": no members");
                    continue;
                }

                Faction faction = new Faction(factionId, leader, section.getString("name", "Unknown"));
                faction.getMembers().clear();
                faction.getMembers().addAll(members);
                faction.setLeader(leader);
                faction.setDescription(section.getString("description", ""));
                faction.setRules(section.getString("rules", ""));
                faction.setPower(section.getInt("power", faction.getPower()));
                faction.setMaxPower(section.getInt("maxPower", faction.getMaxPower()));
                faction.setPowerBoost(section.getInt("powerBoost", 0));
                faction.setPoints(section.getDouble("points", 0));
                faction.setPvpPoints(section.getDouble("pvpPoints", 0));
                faction.setExpeditionPoints(section.getDouble("expeditionPoints", 0));
                faction.setTnt(section.getInt("tnt", 0));
                faction.setStrikes(section.getInt("strikes", 0));
                faction.setMaxVaults(section.getInt("maxVaults", faction.getMaxVaults()));
                faction.setMoney(section.getDouble("money", 0));
                faction.setOpen(section.getBoolean("open", false));
                faction.setPeaceful(section.getBoolean("peaceful", false));
                faction.setPermanent(section.getBoolean("permanent", false));
                faction.setGrace(section.getBoolean("grace", false));
                faction.setShieldStartHour(section.getInt("shieldStartHour", -1));
                faction.setShieldSetAt(section.getLong("shieldSetAt", 0L));
                faction.setDefaultRank(parseRole(section.getString("defaultRank", "MEMBER")));
                if (section.contains("creationDate")) {
                    faction.setCreationDate(new Date(section.getLong("creationDate")));
                }
                faction.setAllyIds(readUuidSet(section.getStringList("allyIds")));
                faction.setEnemyIds(readUuidSet(section.getStringList("enemyIds")));
                faction.setTruceIds(readUuidSet(section.getStringList("truceIds")));
                faction.setBanned(readUuidSet(section.getStringList("banned")));
                faction.setBaseClaimKey(section.getString("baseClaimKey"));
                faction.setCoreRaidCooldown(section.getLong("coreRaidCooldown", 0L));
                faction.setCorePlacedAt(section.getLong("corePlacedAt", 0L));
                faction.setCoreLocation(parseLocation(section.getString("core")));
                faction.setHome(parseLocation(section.getString("home")));

                ConfigurationSection warpsSection = section.getConfigurationSection("warps");
                Map<String, NamedLocation> warps = new HashMap<>();
                if (warpsSection != null) {
                    for (String warpName : warpsSection.getKeys(false)) {
                        NamedLocation location = parseLocation(warpsSection.getString(warpName));
                        if (location != null) {
                            warps.put(warpName.toLowerCase(), location);
                        }
                    }
                }
                faction.setWarps(warps);

                Set<String> claimKeys = new HashSet<>(section.getStringList("claims"));
                faction.setClaims(claimKeys);
                for (String claimKey : claimKeys) {
                    claims.put(claimKey, factionId);
                }
                faction.recalculatePower();
                factions.put(factionId, faction);
            }
        }

        readYamlInvites(yaml.getConfigurationSection("invites"), invites);
        readYamlInvites(yaml.getConfigurationSection("altInvites"), altInvites);
        return new LoadedData(factions, playerToFaction, claims, invites, altInvites);
    }

    public record LoadedData(Map<UUID, Faction> factions, Map<UUID, UUID> playerToFaction, Map<String, UUID> claims,
                             Map<UUID, Set<UUID>> invites, Map<UUID, Set<UUID>> altInvites) {
    }
}

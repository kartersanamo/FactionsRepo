package com.kartersanamo.rank;

import com.kartersanamo.core.config.PluginConfig;
import com.kartersanamo.rank.event.PlayerRankChangeEvent;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import java.util.*;

public final class RankManager {

    private static final int MAX_PREFIX_LENGTH = 16;

    private final RankPlugin plugin;
    private final RankStore store;
    private final Map<String, Rank> ranks = new LinkedHashMap<>();
    private final Map<String, String> lookup = new LinkedHashMap<>();
    private String defaultRank = "member";

    RankManager(RankPlugin plugin) {
        this.plugin = plugin;
        this.store = new RankStore();
    }

    boolean setup() {
        if (!store.setup()) {
            return false;
        }
        reloadRanks();
        return !ranks.isEmpty();
    }

    private static String normalizeKey(String value) {
        return value.trim().toLowerCase(Locale.ROOT).replace(' ', '-');
    }

    String defaultRank() {
        return defaultRank;
    }

    static String clipPrefix(String prefix) {
        if (prefix == null || prefix.isEmpty()) {
            return "";
        }
        if (prefix.length() <= MAX_PREFIX_LENGTH) {
            return prefix;
        }
        int end = MAX_PREFIX_LENGTH;
        if (prefix.charAt(end - 1) == org.bukkit.ChatColor.COLOR_CHAR) {
            end--;
        }
        return prefix.substring(0, end);
    }

    private static Material parseMaterial(String value) {
        if (value == null || value.isBlank()) {
            return Material.PAPER;
        }
        try {
            return Material.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ignored) {
            return Material.PAPER;
        }
    }

    void reloadRanks() {
        PluginConfig config = RankPlugin.config();
        ranks.clear();
        lookup.clear();
        ConfigurationSection section = config.raw().getConfigurationSection("ranks");
        if (section != null) {
            for (String key : section.getKeys(false)) {
                ConfigurationSection rankSection = section.getConfigurationSection(key);
                if (rankSection == null) {
                    continue;
                }
                String id = normalizeKey(key);
                String inherit = rankSection.getString("inherit");
                if (inherit != null && inherit.isBlank()) {
                    inherit = null;
                } else if (inherit != null) {
                    inherit = normalizeKey(inherit);
                }
                String prefix = rankSection.getString("prefix", "");
                String translatedPrefix = prefix == null ? "" : org.bukkit.ChatColor.translateAlternateColorCodes('&', prefix);
                if (translatedPrefix.length() > MAX_PREFIX_LENGTH) {
                    plugin.getLogger().warning("Rank " + id + " prefix is longer than " + MAX_PREFIX_LENGTH + " characters.");
                    prefix = clipPrefix(translatedPrefix);
                }
                boolean staff = rankSection.getBoolean("staff", false);
                Rank rank = new Rank(
                        id,
                        rankSection.getString("display-name", id),
                        rankSection.getString("group", staff ? "staff" : "player"),
                        rankSection.getInt("weight", 0),
                        inherit,
                        staff,
                        prefix == null ? "" : prefix,
                        rankSection.getString("color", "&f"),
                        parseMaterial(rankSection.getString("material", "PAPER")),
                        rankSection.getStringList("aliases"),
                        rankSection.getStringList("perks"),
                        rankSection.getStringList("commands")
                );
                ranks.put(id, rank);
                index(id, id);
                index(rank.displayName(), id);
                index(rank.displayName().replace(" ", ""), id);
                index(rank.displayName().replace(" ", "-"), id);
                for (String alias : rank.aliases()) {
                    index(alias, id);
                }
            }
        }

        String configuredDefault = config.getString("default-rank", "member");
        defaultRank = configuredDefault == null ? "member" : normalizeKey(configuredDefault);
        if (!ranks.containsKey(defaultRank) && !ranks.isEmpty()) {
            defaultRank = ranks.keySet().iterator().next();
            plugin.getLogger().warning("default-rank is missing from ranks. Using " + defaultRank + ".");
        }

        for (Rank rank : ranks.values()) {
            if (rank.inherit() != null && !ranks.containsKey(rank.inherit())) {
                plugin.getLogger().warning("Rank " + rank.id() + " inherits unknown rank " + rank.inherit() + ".");
            }
        }
    }

    boolean hasRank(String rankId) {
        return resolveId(rankId) != null;
    }

    String resolveId(String input) {
        if (input == null || input.isBlank()) {
            return null;
        }
        String key = normalizeKey(input);
        String resolved = lookup.get(key);
        if (resolved != null) {
            return resolved;
        }
        return lookup.get(key.replace("+", "-plus").replace("_", "-"));
    }

    List<Rank> getRanks() {
        List<Rank> list = new ArrayList<>(ranks.values());
        list.sort(Comparator.comparingInt(Rank::weight).thenComparing(Rank::id));
        return list;
    }

    Rank getRankData(String rankId) {
        String resolved = resolveId(rankId);
        if (resolved == null) {
            return ranks.get(defaultRank);
        }
        Rank rank = ranks.get(resolved);
        return rank != null ? rank : ranks.get(defaultRank);
    }

    List<String> rankIds() {
        return getRanks().stream().map(Rank::id).toList();
    }

    List<String> inheritChain(String rankId) {
        List<String> reversed = new ArrayList<>();
        Set<String> seen = new LinkedHashSet<>();
        String current = normalizeExisting(rankId);
        while (current != null && seen.add(current)) {
            reversed.add(current);
            Rank rank = ranks.get(current);
            current = rank == null ? null : rank.inherit();
            if (current != null && !ranks.containsKey(current)) {
                break;
            }
        }
        List<String> chain = new ArrayList<>(reversed.size());
        for (int i = reversed.size() - 1; i >= 0; i--) {
            chain.add(reversed.get(i));
        }
        return chain;
    }

    Rank rankOf(UUID uuid) {
        return getRankData(getRank(uuid));
    }

    String getRank(String name) {
        UUID uuid = store.resolveUuid(name);
        return uuid == null ? defaultRank : getRank(uuid);
    }

    List<Rank> ranksInGroup(String group) {
        return getRanks().stream().filter(rank -> rank.group().equalsIgnoreCase(group)).toList();
    }

    public void unload(UUID uuid) {
        store.unload(uuid);
    }

    String getRank(UUID uuid) {
        String stored = store.lookupStoredRank(uuid, defaultRank);
        String resolved = resolveId(stored);
        return resolved != null ? resolved : defaultRank;
    }

    public void load(Player player) {
        if (player == null) {
            return;
        }
        store.load(player.getUniqueId(), player.getName(), defaultRank);
        String stored = store.getRank(player.getUniqueId());
        String resolved = resolveId(stored);
        if (resolved == null) {
            store.save(player.getUniqueId(), player.getName(), defaultRank);
        } else if (!resolved.equals(stored)) {
            store.save(player.getUniqueId(), player.getName(), resolved);
        }
    }

    boolean setRank(UUID uuid, String name, String rankId) {
        String next = resolveId(rankId);
        if (uuid == null || next == null) {
            return false;
        }
        String previous = getRank(uuid);
        if (!store.save(uuid, name == null ? store.resolveName(uuid) : name, next)) {
            return false;
        }
        if (!previous.equals(next)) {
            Bukkit.getPluginManager().callEvent(new PlayerRankChangeEvent(uuid, previous, next));
        }
        Player online = Bukkit.getPlayer(uuid);
        if (online != null) {
            plugin.getDisplay().apply(online);
        }
        return true;
    }

    UUID resolveUuid(String name) {
        return store.resolveUuid(name);
    }

    String resolveName(UUID uuid) {
        return store.resolveName(uuid);
    }

    Rank nextRank(String rankId) {
        List<Rank> ordered = getRanks();
        String current = resolveId(rankId);
        for (int i = 0; i < ordered.size(); i++) {
            if (ordered.get(i).id().equals(current) && i + 1 < ordered.size()) {
                return ordered.get(i + 1);
            }
        }
        return null;
    }

    Rank previousRank(String rankId) {
        List<Rank> ordered = getRanks();
        String current = resolveId(rankId);
        for (int i = 0; i < ordered.size(); i++) {
            if (ordered.get(i).id().equals(current) && i > 0) {
                return ordered.get(i - 1);
            }
        }
        return null;
    }

    private void index(String raw, String id) {
        if (raw == null || raw.isBlank()) {
            return;
        }
        lookup.put(normalizeKey(raw), id);
    }

    private String normalizeExisting(String rankId) {
        String resolved = resolveId(rankId);
        return resolved != null ? resolved : defaultRank;
    }
}

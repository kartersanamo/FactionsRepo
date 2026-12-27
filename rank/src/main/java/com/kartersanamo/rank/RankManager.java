package com.kartersanamo.rank;

import com.kartersanamo.core.config.PluginConfig;
import com.kartersanamo.rank.event.PlayerRankChangeEvent;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import java.util.*;

public final class RankManager {

    private final RankPlugin plugin;
    private final RankStore store;
    private final Map<String, Rank> ranks = new LinkedHashMap<>();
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

    void reloadRanks() {
        PluginConfig config = RankPlugin.config();
        ranks.clear();
        ConfigurationSection section = config.raw().getConfigurationSection("ranks");
        if (section != null) {
            for (String key : section.getKeys(false)) {
                ConfigurationSection rankSection = section.getConfigurationSection(key);
                if (rankSection == null) {
                    continue;
                }
                String id = key.toLowerCase(Locale.ROOT);
                String inherit = rankSection.getString("inherit");
                if (inherit != null && inherit.isBlank()) {
                    inherit = null;
                } else if (inherit != null) {
                    inherit = inherit.toLowerCase(Locale.ROOT);
                }
                ranks.put(id, new Rank(
                        id,
                        rankSection.getString("display-name", id),
                        rankSection.getInt("weight", 0),
                        inherit,
                        rankSection.getBoolean("staff", false),
                        rankSection.getString("prefix", ""),
                        rankSection.getString("color", "&f")
                ));
            }
        }

        String configuredDefault = config.getString("default-rank", "member");
        defaultRank = configuredDefault == null ? "member" : configuredDefault.toLowerCase(Locale.ROOT);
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

    String defaultRank() {
        return defaultRank;
    }

    boolean hasRank(String rankId) {
        return rankId != null && ranks.containsKey(rankId.toLowerCase(Locale.ROOT));
    }

    Rank getRankData(String rankId) {
        if (rankId == null) {
            return ranks.get(defaultRank);
        }
        Rank rank = ranks.get(rankId.toLowerCase(Locale.ROOT));
        return rank != null ? rank : ranks.get(defaultRank);
    }

    List<Rank> getRanks() {
        List<Rank> list = new ArrayList<>(ranks.values());
        list.sort(Comparator.comparingInt(Rank::weight).thenComparing(Rank::id));
        return list;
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

    String getRank(UUID uuid) {
        String stored = store.lookupStoredRank(uuid, defaultRank);
        return hasRank(stored) ? stored : defaultRank;
    }

    String getRank(String name) {
        UUID uuid = store.resolveUuid(name);
        return uuid == null ? defaultRank : getRank(uuid);
    }

    public void load(Player player) {
        if (player == null) {
            return;
        }
        store.load(player.getUniqueId(), player.getName(), defaultRank);
        String stored = store.getRank(player.getUniqueId());
        if (stored != null && !hasRank(stored)) {
            store.save(player.getUniqueId(), player.getName(), defaultRank);
        }
    }

    public void unload(UUID uuid) {
        store.unload(uuid);
    }

    boolean setRank(UUID uuid, String name, String rankId) {
        if (uuid == null || !hasRank(rankId)) {
            return false;
        }
        String next = rankId.toLowerCase(Locale.ROOT);
        String previous = getRank(uuid);
        if (!store.save(uuid, name == null ? store.resolveName(uuid) : name, next)) {
            return false;
        }
        if (!previous.equals(next)) {
            Bukkit.getPluginManager().callEvent(new PlayerRankChangeEvent(uuid, previous, next));
        }
        return true;
    }

    UUID resolveUuid(String name) {
        return store.resolveUuid(name);
    }

    String resolveName(UUID uuid) {
        return store.resolveName(uuid);
    }

    private String normalizeExisting(String rankId) {
        if (rankId == null || rankId.isBlank()) {
            return defaultRank;
        }
        String id = rankId.toLowerCase(Locale.ROOT);
        return ranks.containsKey(id) ? id : defaultRank;
    }
}

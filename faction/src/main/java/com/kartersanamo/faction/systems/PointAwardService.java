package com.kartersanamo.faction.systems;

import com.kartersanamo.core.config.PluginConfig;
import com.kartersanamo.faction.model.Faction;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Awards faction points for server activities. A placed Faction Core is required to earn points.
 * Award amounts and intervals are loaded from {@code config.yml}.
 */
public class PointAwardService {
    public static final String VALUE_TOP = "value-top";
    public static final String RAID_RIOT = "raid-riot";
    public static final String BIG_RAID_EVENT = "big-raid-event";
    public static final String SMALL_RAID_EVENT = "small-raid-event";
    public static final String RAID_OUTPOST = "raid-outpost";
    public static final String HAVOC_OUTPOST = "havoc-outpost";
    public static final String HAVOC_BREACH = "havoc-breach";
    public static final String RAID_BASH_SIDE = "raid-bash-side";
    public static final String RAID_BASH_MAIN = "raid-bash-main";
    public static final String SUNKEN_OUTPOST = "sunken-outpost";
    public static final String STRONGHOLDS = "strongholds";
    public static final String OUTPOSTS = "outposts";
    public static final String CHAT_GAMES = "chat-games";
    public static final String CHALLENGES = "challenges";
    public static final String QUESTS = "quests";
    public static final String LMS = "lms";
    public static final String BOSSES = "bosses";
    public static final String MINI_GAMES = "mini-games";
    public static final String DEAD_MANS_CHEST = "dead-mans-chest";
    public static final String CORE_RAID = "core-raid";

    private final FactionRegistry registry;
    private final PluginConfig config;
    private final Map<String, Double> awards = new LinkedHashMap<>();
    private final Map<String, Integer> intervals = new LinkedHashMap<>();
    private final List<Double> valueTopRankPoints = new ArrayList<>();
    private int valueTopIntervalMinutes = 15;
    private BukkitTask valueTopTask;

    public PointAwardService(FactionRegistry registry) {
        this.registry = registry;
        this.config = new PluginConfig(registry.getPlugin());
        loadValues();
    }

    public void start() {
        stop();
        config.reload();
        loadValues();
        JavaPlugin plugin = registry.getPlugin();
        long intervalTicks = 20L * 60L * Math.max(1, valueTopIntervalMinutes);
        valueTopTask = Bukkit.getScheduler().runTaskTimer(plugin, this::awardValueTop, intervalTicks, intervalTicks);
    }

    public void stop() {
        if (valueTopTask != null) {
            valueTopTask.cancel();
            valueTopTask = null;
        }
    }

    public double pointsFor(String sourceId) {
        return awards.getOrDefault(sourceId, 0D);
    }

    public int intervalMinutes(String sourceId) {
        return intervals.getOrDefault(sourceId, 0);
    }

    public long intervalMillis(String sourceId) {
        int minutes = intervalMinutes(sourceId);
        return minutes <= 0 ? 0L : TimeUnit.MINUTES.toMillis(minutes);
    }

    public int valueTopIntervalMinutes() {
        return valueTopIntervalMinutes;
    }

    public double valueTopPointsForRank(int rank) {
        if (rank < 1 || rank > valueTopRankPoints.size()) {
            return 0D;
        }
        return valueTopRankPoints.get(rank - 1);
    }

    public int valueTopRankCount() {
        return valueTopRankPoints.size();
    }

    public boolean awardConfigured(Player player, String sourceId) {
        if (player == null) {
            return false;
        }
        Faction faction = registry.getFaction(player.getUniqueId());
        return award(faction, sourceId, pointsFor(sourceId), player);
    }

    public boolean awardConfigured(Faction faction, String sourceId) {
        return award(faction, sourceId, pointsFor(sourceId), null);
    }

    public boolean award(Faction faction, String reason, double amount) {
        return award(faction, reason, amount, null);
    }

    public boolean award(Faction faction, String reason, double amount, Player notify) {
        if (faction == null || amount == 0D) {
            return false;
        }
        if (amount > 0D && !"Manual".equals(reason) && !faction.hasCorePlaced()) {
            notifyMissingCore(faction, notify);
            return false;
        }
        faction.setPoints(faction.getPoints() + amount);
        registry.save();
        if (amount > 0D && notify != null) {
            registry.getMessages().send(notify, "points.earned",
                    "points", Faction.formatPoints(amount),
                    "reason", reason == null ? "activity" : reason);
        }
        return true;
    }

    private void loadValues() {
        awards.clear();
        intervals.clear();
        valueTopRankPoints.clear();

        ConfigurationSection root = config.raw().getConfigurationSection("base-points");
        if (root == null) {
            applyDefaults();
            return;
        }

        loadValueTop(root.getConfigurationSection(VALUE_TOP));

        for (String key : root.getKeys(false)) {
            if (VALUE_TOP.equals(key)) {
                continue;
            }
            if (root.isConfigurationSection(key)) {
                ConfigurationSection section = root.getConfigurationSection(key);
                awards.put(key, section.getDouble("points", 0D));
                int interval = section.getInt("interval-minutes", 0);
                if (interval > 0) {
                    intervals.put(key, interval);
                }
            } else if (root.isDouble(key) || root.isInt(key)) {
                awards.put(key, root.getDouble(key));
            }
        }

        if (awards.isEmpty()) {
            applyDefaultAwards();
        }
        if (valueTopRankPoints.isEmpty()) {
            applyDefaultValueTop();
        }
    }

    private void loadValueTop(ConfigurationSection section) {
        if (section == null) {
            applyDefaultValueTop();
            return;
        }

        valueTopIntervalMinutes = section.getInt("interval-minutes", 15);

        for (int rank = 1; rank <= 10; rank++) {
            if (!section.contains("rank-" + rank)) {
                break;
            }
            valueTopRankPoints.add(section.getDouble("rank-" + rank));
        }
    }

    private void applyDefaults() {
        applyDefaultValueTop();
        applyDefaultAwards();
    }

    private void applyDefaultAwards() {
        awards.put(RAID_RIOT, 100D);
        awards.put(BIG_RAID_EVENT, 300D);
        awards.put(SMALL_RAID_EVENT, 30D);
        awards.put(RAID_OUTPOST, 7D);
        awards.put(HAVOC_OUTPOST, 5D);
        awards.put(HAVOC_BREACH, 2D);
        awards.put(RAID_BASH_SIDE, 75D);
        awards.put(RAID_BASH_MAIN, 500D);
        awards.put(SUNKEN_OUTPOST, 5D);
        awards.put(STRONGHOLDS, 4D);
        awards.put(OUTPOSTS, 3D);
        awards.put(CHAT_GAMES, 1D);
        awards.put(CHALLENGES, 1D);
        awards.put(QUESTS, 1D);
        awards.put(LMS, 1D);
        awards.put(DEAD_MANS_CHEST, 10D);
        awards.put(BOSSES, 0.2D);
        awards.put(MINI_GAMES, 2D);

        intervals.put(RAID_OUTPOST, 30);
        intervals.put(HAVOC_OUTPOST, 30);
        intervals.put(SUNKEN_OUTPOST, 60);
        intervals.put(STRONGHOLDS, 60);
        intervals.put(OUTPOSTS, 60);
        intervals.put(LMS, 45);
    }

    private void applyDefaultValueTop() {
        valueTopIntervalMinutes = 15;
        valueTopRankPoints.clear();
        valueTopRankPoints.add(4D);
        valueTopRankPoints.add(3D);
        valueTopRankPoints.add(2D);
        for (int i = 0; i < 7; i++) {
            valueTopRankPoints.add(1D);
        }
    }

    private void awardValueTop() {
        List<Faction> ranked = registry.listFactionsSortedByValue();
        int limit = Math.min(valueTopRankPoints.size(), ranked.size());
        for (int i = 0; i < limit; i++) {
            Faction faction = ranked.get(i);
            if (faction.hasCorePlaced()) {
                award(faction, VALUE_TOP, valueTopPointsForRank(i + 1), null);
            }
        }
    }

    private void notifyMissingCore(Faction faction, Player notify) {
        if (notify != null) {
            registry.getMessages().send(notify, "points.missing-core");
            return;
        }
        registry.broadcastToFaction(faction, "points.missing-core");
    }
}

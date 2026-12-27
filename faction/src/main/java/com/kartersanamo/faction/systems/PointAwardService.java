package com.kartersanamo.faction.systems;

import com.kartersanamo.faction.model.Faction;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Awards faction points for server activities. A placed Faction Core is required to earn points.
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

    private static final double[] VALUE_TOP_POINTS = {4D, 3D, 2D, 1D, 1D, 1D, 1D, 1D, 1D, 1D};
    private static final long VALUE_TOP_INTERVAL_TICKS = 20L * 60L * 15L;

    private final FactionRegistry registry;
    private final Map<String, Double> awards = new LinkedHashMap<>();
    private final Map<String, Integer> intervals = new LinkedHashMap<>();
    private BukkitTask valueTopTask;

    public PointAwardService(FactionRegistry registry) {
        this.registry = registry;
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

    public void start() {
        stop();
        JavaPlugin plugin = registry.getPlugin();
        valueTopTask = Bukkit.getScheduler().runTaskTimer(plugin, this::awardValueTop, VALUE_TOP_INTERVAL_TICKS, VALUE_TOP_INTERVAL_TICKS);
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

    public int valueTopIntervalMinutes() {
        return 15;
    }

    public double valueTopPointsForRank(int rank) {
        if (rank < 1 || rank > VALUE_TOP_POINTS.length) {
            return 0D;
        }
        return VALUE_TOP_POINTS[rank - 1];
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

    private void awardValueTop() {
        List<Faction> ranked = registry.listFactionsSortedByValue();
        int limit = Math.min(VALUE_TOP_POINTS.length, ranked.size());
        for (int i = 0; i < limit; i++) {
            Faction faction = ranked.get(i);
            if (faction.hasCorePlaced()) {
                award(faction, VALUE_TOP, VALUE_TOP_POINTS[i], null);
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

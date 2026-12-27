package com.kartersanamo.faction.systems;

import com.kartersanamo.core.config.PluginConfig;
import com.kartersanamo.faction.model.ChunkClaim;
import com.kartersanamo.faction.model.Faction;
import com.kartersanamo.faction.model.FactionPlayer;
import com.kartersanamo.faction.model.FactionResult;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.time.DateTimeException;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Timed faction shields. Each faction picks an hourly window of {@code duration-hours}.
 * The first activation waits {@code first-activation-delay-hours} after the time is set.
 */
public class ShieldService {
    private static final Pattern TIME_PATTERN = Pattern.compile(
            "^(\\d{1,2})(?::00)?\\s*(am|pm)?$",
            Pattern.CASE_INSENSITIVE
    );

    private final FactionRegistry registry;
    private final PluginConfig config;
    private final Map<UUID, Long> announcedWindowStart = new HashMap<>();
    private int durationHours = 7;
    private int delayHours = 24;
    private ZoneId zoneId = ZoneId.of("America/New_York");
    private BukkitTask task;

    public ShieldService(FactionRegistry registry) {
        this.registry = registry;
        this.config = new PluginConfig(registry.getPlugin());
        loadValues();
    }

    public static String formatHour(int hour24) {
        int hour = Math.floorMod(hour24, 24);
        String suffix = hour < 12 ? "am" : "pm";
        int display = hour % 12;
        if (display == 0) {
            display = 12;
        }
        return display + suffix;
    }

    public void start() {
        stop();
        config.reload();
        loadValues();
        announcedWindowStart.clear();
        int hour = ZonedDateTime.now(zoneId).getHour();
        for (Faction faction : registry.getAllFactions()) {
            if (isActive(faction) && faction.hasShieldTime() && isInWindow(faction.getShieldStartHour(), hour)) {
                announcedWindowStart.put(faction.getId(), currentWindowStartMillis(faction.getShieldStartHour()));
            }
        }
        task = Bukkit.getScheduler().runTaskTimer(registry.getPlugin(), this::tick, 20L, 20L * 15L);
    }

    public void stop() {
        if (task != null) {
            task.cancel();
            task = null;
        }
    }

    public int getDurationHours() {
        return durationHours;
    }

    public int getDelayHours() {
        return delayHours;
    }

    public boolean isActive(Faction faction) {
        if (faction == null) {
            return false;
        }
        if (faction.isGrace()) {
            return true;
        }
        if (!faction.hasShieldTime()) {
            return false;
        }
        if (System.currentTimeMillis() < firstActivationAt(faction)) {
            return false;
        }
        return isInWindow(faction.getShieldStartHour(), ZonedDateTime.now(zoneId).getHour());
    }

    public boolean isBaseShielded(Location location) {
        if (location == null || location.getWorld() == null) {
            return false;
        }
        return isBaseShielded(ChunkClaim.from(location));
    }

    public boolean isBaseShielded(ChunkClaim claim) {
        Faction faction = registry.getFactionAt(claim);
        return faction != null && faction.isBaseClaim(claim.toKey()) && isActive(faction);
    }

    public FactionResult setShieldTime(Player player, String rawTime) {
        Faction faction = registry.getFaction(player.getUniqueId());
        if (faction == null) {
            return FactionResult.NOT_IN_FACTION;
        }
        FactionPlayer member = faction.getMember(player.getUniqueId());
        if (member == null || !member.getRole().canSetHome()) {
            return FactionResult.NO_PERMISSION;
        }
        Integer hour = parseHour(rawTime);
        if (hour == null) {
            return FactionResult.INVALID_TIME;
        }
        faction.setShieldStartHour(hour);
        faction.setShieldSetAt(System.currentTimeMillis());
        announcedWindowStart.remove(faction.getId());
        registry.save();
        return FactionResult.SUCCESS;
    }

    public String windowLabel(int startHour) {
        return formatHour(startHour) + " - " + formatHour(startHour + durationHours);
    }

    public String factionWindowLabel(Faction faction) {
        if (faction == null || !faction.hasShieldTime()) {
            return "No time set.";
        }
        return windowLabel(faction.getShieldStartHour());
    }

    public String statusLabel(Faction faction) {
        return isActive(faction) ? "&aOn" : "&cOff";
    }

    public List<String> optionLabels() {
        List<String> options = new ArrayList<>(24);
        for (int hour = 0; hour < 24; hour++) {
            options.add(windowLabel(hour));
        }
        return options;
    }

    public long firstActivationAt(Faction faction) {
        return faction.getShieldSetAt() + TimeUnit.HOURS.toMillis(delayHours);
    }

    public String delayRemaining(Faction faction) {
        if (faction == null || !faction.hasShieldTime()) {
            return "0h";
        }
        long remaining = firstActivationAt(faction) - System.currentTimeMillis();
        if (remaining <= 0L) {
            return "0h";
        }
        long hours = TimeUnit.MILLISECONDS.toHours(remaining);
        long minutes = TimeUnit.MILLISECONDS.toMinutes(remaining) % 60L;
        if (hours <= 0L) {
            return minutes + "m";
        }
        return hours + "h " + minutes + "m";
    }

    public boolean waitingForFirstActivation(Faction faction) {
        return faction != null && faction.hasShieldTime() && System.currentTimeMillis() < firstActivationAt(faction);
    }

    public Integer parseHour(String rawTime) {
        if (rawTime == null || rawTime.isBlank()) {
            return null;
        }
        String text = rawTime.trim().toLowerCase(Locale.ROOT).replace(" ", "");
        int dash = text.indexOf('-');
        if (dash > 0) {
            text = text.substring(0, dash);
        }
        Matcher matcher = TIME_PATTERN.matcher(text);
        if (!matcher.matches()) {
            return null;
        }
        int hour = Integer.parseInt(matcher.group(1));
        String suffix = matcher.group(2);
        if (suffix != null) {
            if (hour < 1 || hour > 12) {
                return null;
            }
            boolean pm = suffix.equalsIgnoreCase("pm");
            if (hour == 12) {
                return pm ? 12 : 0;
            }
            return pm ? hour + 12 : hour;
        }
        if (hour < 0 || hour > 23) {
            return null;
        }
        return hour;
    }

    private void tick() {
        long now = System.currentTimeMillis();
        int hour = ZonedDateTime.now(zoneId).getHour();
        for (Faction faction : registry.getAllFactions()) {
            if (!isActive(faction) || faction.isGrace() || !faction.hasShieldTime()) {
                continue;
            }
            if (!isInWindow(faction.getShieldStartHour(), hour)) {
                continue;
            }
            long windowStart = currentWindowStartMillis(faction.getShieldStartHour());
            Long last = announcedWindowStart.get(faction.getId());
            if (last != null && last == windowStart) {
                continue;
            }
            announcedWindowStart.put(faction.getId(), windowStart);
            if (now >= firstActivationAt(faction)) {
                registry.broadcastToFaction(faction, "shield.activated",
                        "window", factionWindowLabel(faction),
                        "hours", durationHours);
            }
        }
    }

    private long currentWindowStartMillis(int startHour) {
        ZonedDateTime now = ZonedDateTime.now(zoneId);
        ZonedDateTime start = now.withHour(startHour).withMinute(0).withSecond(0).withNano(0);
        if (now.getHour() < startHour) {
            start = start.minusDays(1);
        }
        return start.toInstant().toEpochMilli();
    }

    private boolean isInWindow(int startHour, int currentHour) {
        if (durationHours >= 24) {
            return true;
        }
        int endHour = Math.floorMod(startHour + durationHours, 24);
        if (startHour < endHour) {
            return currentHour >= startHour && currentHour < endHour;
        }
        return currentHour >= startHour || currentHour < endHour;
    }

    private void loadValues() {
        durationHours = Math.max(1, Math.min(24, config.getInt("shield.duration-hours", 7)));
        delayHours = Math.max(0, config.getInt("shield.first-activation-delay-hours", 24));
        String timezone = config.getString("shield.timezone", "America/New_York");
        try {
            zoneId = ZoneId.of(timezone == null || timezone.isBlank() ? "America/New_York" : timezone);
        } catch (DateTimeException exception) {
            zoneId = ZoneId.of("America/New_York");
        }
    }
}

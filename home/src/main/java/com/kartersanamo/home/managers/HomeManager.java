package com.kartersanamo.home.managers;

import com.kartersanamo.core.util.ColorUtil;
import com.kartersanamo.core.util.LocationUtil;
import com.kartersanamo.core.util.TimeUtil;
import com.kartersanamo.home.HomeMessages;
import com.kartersanamo.home.HomePlugin;
import com.kartersanamo.home.models.Home;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.*;

public class HomeManager {

    private final Map<UUID, Map<String, Home>> homes;
    private final Plugin plugin;
    private final HomeStore store;

    public HomeManager(Plugin plugin) {
        this.plugin = plugin;
        this.homes = new HashMap<>();
        this.store = new HomeStore(plugin);
    }

    public boolean setup() {
        return store.setup();
    }

    public Set<UUID> getKnownHomeOwners() {
        return store.knownOwners();
    }

    public Set<String> getKnownHomeOwnerNames() {
        Set<String> ownerNames = new HashSet<>();
        for (UUID ownerId : getKnownHomeOwners()) {
            OfflinePlayer offlinePlayer = plugin.getServer().getOfflinePlayer(ownerId);
            if (offlinePlayer.getName() != null && !offlinePlayer.getName().isBlank()) {
                ownerNames.add(offlinePlayer.getName());
            }
        }
        return ownerNames;
    }

    public UUID resolvePlayerUuid(String playerName) {
        if (playerName == null || playerName.isBlank()) {
            return null;
        }

        for (Player player : plugin.getServer().getOnlinePlayers()) {
            if (player.getName().equalsIgnoreCase(playerName)) {
                return player.getUniqueId();
            }
        }

        for (UUID ownerId : getKnownHomeOwners()) {
            OfflinePlayer offlinePlayer = plugin.getServer().getOfflinePlayer(ownerId);
            String name = offlinePlayer.getName();
            if (name != null && name.equalsIgnoreCase(playerName)) {
                return ownerId;
            }
        }
        return null;
    }

    public void loadHomes(UUID uuid) {
        homes.put(uuid, store.load(uuid));
    }

    public void unloadHomes(UUID uuid) {
        homes.remove(uuid);
    }

    private void saveHomes(UUID uuid) {
        store.save(uuid, homes.get(uuid));
    }

    public void addHome(UUID uuid, Home home) {
        homes.computeIfAbsent(uuid, k -> new HashMap<>()).put(home.getId(), home);
        saveHomes(uuid);
    }

    public boolean exists(UUID uuid, String name) {
        return getHome(uuid, name) != null;
    }

    public Map<String, Home> getHomes(UUID uuid) {
        ensureLoaded(uuid);
        return homes.get(uuid);
    }

    public Home getHome(UUID uuid, String name) {
        ensureLoaded(uuid);
        Map<String, Home> playerHomes = homes.get(uuid);
        if (playerHomes == null || name == null) {
            return null;
        }
        for (Home home : playerHomes.values()) {
            if (home.getDisplayName().equalsIgnoreCase(name)) {
                return home;
            }
        }
        return null;
    }

    public boolean isHomeNameCorrectSize(String newName) {
        int min = HomePlugin.config().getInt("home.name.min-length", 3);
        int max = HomePlugin.config().getInt("home.name.max-length", 16);
        return newName.length() < min || newName.length() > max;
    }

    public void deleteHome(UUID uniqueId, String homeName) {
        ensureLoaded(uniqueId);
        Map<String, Home> playerHomes = homes.get(uniqueId);
        if (playerHomes == null) {
            return;
        }
        Home home = getHome(uniqueId, homeName);
        if (home == null) {
            return;
        }
        playerHomes.remove(home.getId());
        saveHomes(uniqueId);
    }

    public int getHomeCount(UUID uuid) {
        ensureLoaded(uuid);
        Map<String, Home> playerHomes = homes.get(uuid);
        return playerHomes != null ? playerHomes.size() : 0;
    }

    public void update(Home home) {
        UUID uuid = home.getOwner().getUniqueId();
        homes.computeIfAbsent(uuid, k -> new HashMap<>()).put(home.getId(), home);
        saveHomes(uuid);
    }

    public boolean homeNameHasColor(String homeName) {
        return !ChatColor.stripColor(ColorUtil.translate(homeName)).equals(homeName);
    }

    public void sendInfo(Home home, Player player) {
        player.sendMessage(HomeMessages.color("&8&l&m----------------------------------------"));
        player.sendMessage(HomeMessages.color("&4&lHome Information"));
        player.sendMessage(HomeMessages.color("&4&l"));
        for (String line : getInformationLines(home)) {
            player.sendMessage(line);
        }
        player.sendMessage(HomeMessages.color("&8&l&m----------------------------------------"));
    }

    public List<String> getInformationLines(Home home) {
        List<String> lines = new ArrayList<>();
        lines.add(HomeMessages.color("&7Name - " + home.getDisplayName()));
        lines.add(HomeMessages.color("&7Created At - " + TimeUtil.formatUnix(home.getCreatedAt())));
        lines.add(HomeMessages.color("&7Last Used - " + TimeUtil.formatUnix(home.getLastUsedAt())));
        lines.add(HomeMessages.color("&7Material - " + home.getMaterial().name()));
        lines.add(HomeMessages.color("&7Location - " + LocationUtil.format(home.getLocation())));
        if (home.getLore() == null || home.getLore().isEmpty()) {
            lines.add(HomeMessages.color("&7Lore - None"));
        } else {
            lines.add(HomeMessages.color("&7Lore - "));
            for (String loreLine : home.getLore()) {
                lines.add(HomeMessages.color("&8> &7" + loreLine));
            }
        }
        return lines;
    }

    private void ensureLoaded(UUID uuid) {
        if (!homes.containsKey(uuid)) {
            loadHomes(uuid);
        }
    }
}

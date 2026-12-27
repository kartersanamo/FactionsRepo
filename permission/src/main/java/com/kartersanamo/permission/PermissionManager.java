package com.kartersanamo.permission;

import com.kartersanamo.rank.RankAPI;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.permissions.PermissionAttachment;
import org.bukkit.plugin.PluginManager;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public final class PermissionManager {

    private final PermissionPlugin plugin;
    private final PermissionStore store;
    private final PermissionCalculator calculator;
    private final Map<UUID, PermissionAttachment> attachments = new ConcurrentHashMap<>();
    private PermissibleInjector injector;

    PermissionManager(PermissionPlugin plugin) {
        this.plugin = plugin;
        this.store = new PermissionStore();
        this.calculator = new PermissionCalculator(store);
    }

    void bindInjector(PermissibleInjector injector) {
        this.injector = injector;
    }

    boolean setup() {
        if (!store.setup()) {
            return false;
        }
        store.load();
        seedIfEmpty();
        return true;
    }

    public void reload() {
        store.load();
        refreshAll();
    }

    public PermissionCheck rankCheck(Player player, String permission) {
        if (player == null) {
            return PermissionCheck.unset();
        }
        return calculator.checkRank(RankAPI.getRank(player.getUniqueId()), permission);
    }

    private static String resolveRank(String rankId) {
        return RankAPI.resolveId(rankId);
    }

    public PermissionCheck checkPlayer(UUID uuid, String permission) {
        if (uuid == null) {
            return PermissionCheck.unset();
        }
        PermissionCheck check = calculator.checkRank(RankAPI.getRank(uuid), permission);
        if (check.isSet()) {
            return check;
        }
        Player player = Bukkit.getPlayer(uuid);
        if (player != null && player.hasPermission(permission)) {
            return new PermissionCheck(true, RankAPI.getRank(uuid), "bukkit-default");
        }
        return check;
    }

    public boolean has(Player player, String permission) {
        return player != null && player.hasPermission(permission);
    }

    public PermissionCheck checkRank(String rankId, String permission) {
        return calculator.checkRank(resolveRank(rankId), permission);
    }

    public Map<String, Boolean> rankNodes(String rankId) {
        return store.nodes(resolveRank(rankId));
    }

    public boolean give(String rankId, String permission) {
        return set(rankId, permission, true);
    }

    public boolean deny(String rankId, String permission) {
        return set(rankId, permission, false);
    }

    public Map<String, Boolean> effectiveNodes(String rankId) {
        return calculator.effectiveNodes(resolveRank(rankId));
    }

    public boolean take(String rankId, String permission) {
        String resolved = resolveRank(rankId);
        if (resolved == null || !PermissionCalculator.validNode(permission)) {
            return false;
        }
        boolean updated = store.unset(resolved, PermissionCalculator.normalize(permission));
        if (updated) {
            refreshAll();
        }
        return updated;
    }

    public List<String> knownNodes() {
        return store.knownNodes();
    }

    public List<String> suggestedNodes() {
        LinkedHashMap<String, Boolean> nodes = new LinkedHashMap<>();
        for (String node : store.knownNodes()) {
            nodes.put(node, true);
        }
        PluginManager pluginManager = Bukkit.getPluginManager();
        pluginManager.getPermissions().forEach(permission -> nodes.put(permission.getName().toLowerCase(Locale.ROOT), true));
        return new ArrayList<>(nodes.keySet());
    }

    public void apply(Player player) {
        if (player == null || injector == null) {
            return;
        }
        injector.inject(player);
    }

    public void refresh(Player player) {
        if (player == null || injector == null) {
            return;
        }
        injector.refresh(player);
    }

    public void refresh(UUID uuid) {
        if (uuid == null) {
            return;
        }
        Player player = Bukkit.getPlayer(uuid);
        if (player != null) {
            refresh(player);
        }
    }

    public void refreshAll() {
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            refresh(player);
        }
    }

    public void remove(Player player) {
        if (player == null) {
            return;
        }
        if (injector != null) {
            injector.uninject(player);
        } else {
            removeAttachment(player);
        }
    }

    void applyAttachment(Player player) {
        if (player == null) {
            return;
        }
        PermissionAttachment attachment = attachments.computeIfAbsent(
                player.getUniqueId(),
                uuid -> player.addAttachment(plugin)
        );
        attachment.getPermissions().keySet().forEach(attachment::unsetPermission);
        Map<String, Boolean> expanded = expandForAttachment(RankAPI.getRank(player.getUniqueId()));
        expanded.forEach(attachment::setPermission);
        player.recalculatePermissions();
    }

    void removeAttachment(Player player) {
        if (player == null) {
            return;
        }
        PermissionAttachment attachment = attachments.remove(player.getUniqueId());
        if (attachment != null) {
            attachment.remove();
        }
    }

    public boolean clear(String rankId) {
        String resolved = resolveRank(rankId);
        if (resolved == null) {
            return false;
        }
        boolean updated = store.clear(resolved);
        if (updated) {
            refreshAll();
        }
        return updated;
    }

    private void seedIfEmpty() {
        if (!store.isEmpty()) {
            return;
        }
        ConfigurationSection seed = PermissionPlugin.config().raw().getConfigurationSection("seed");
        if (seed == null) {
            return;
        }
        int granted = 0;
        for (String rankId : seed.getKeys(false)) {
            if (!RankAPI.hasRank(rankId)) {
                plugin.getLogger().warning("Skipping seed permissions for unknown rank " + rankId + ".");
                continue;
            }
            for (String node : seed.getStringList(rankId)) {
                if (!PermissionCalculator.validNode(node)) {
                    continue;
                }
                if (store.set(rankId, PermissionCalculator.normalize(node), true)) {
                    granted++;
                }
            }
        }
        if (granted > 0) {
            plugin.getLogger().info("Seeded " + granted + " permission(s) from config.");
        }
    }

    private boolean set(String rankId, String permission, boolean value) {
        String resolved = resolveRank(rankId);
        if (resolved == null || !PermissionCalculator.validNode(permission)) {
            return false;
        }
        boolean updated = store.set(resolved, PermissionCalculator.normalize(permission), value);
        if (updated) {
            refreshAll();
        }
        return updated;
    }

    private Map<String, Boolean> expandForAttachment(String rankId) {
        Map<String, Boolean> effective = calculator.effectiveNodes(rankId);
        Map<String, Boolean> expanded = new LinkedHashMap<>(effective);
        List<String> registered = suggestedNodes();
        for (Map.Entry<String, Boolean> entry : effective.entrySet()) {
            String node = entry.getKey();
            if (node.equals("*")) {
                for (String registeredNode : registered) {
                    expanded.putIfAbsent(registeredNode, entry.getValue());
                }
                continue;
            }
            if (!node.endsWith(".*")) {
                continue;
            }
            for (String registeredNode : registered) {
                if (PermissionCalculator.matchesWildcard(node, registeredNode)) {
                    expanded.putIfAbsent(registeredNode, entry.getValue());
                }
            }
        }
        return expanded;
    }
}

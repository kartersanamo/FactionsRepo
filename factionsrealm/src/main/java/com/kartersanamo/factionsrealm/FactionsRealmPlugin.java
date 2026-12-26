package com.kartersanamo.factionsrealm;

import com.kartersanamo.core.CorePlugin;
import com.kartersanamo.core.config.PluginConfig;
import com.kartersanamo.core.util.BungeeUtil;
import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.util.logging.Level;

@Getter
public class FactionsRealmPlugin extends JavaPlugin implements Listener {

    private static FactionsRealmPlugin plugin;
    private PluginConfig pluginConfig;

    private String game;
    private String theme;
    private String version;
    private long startedAt;
    private long graceEndsAt;
    private String hubServer;

    public static FactionsRealmPlugin getInstance() {
        return plugin;
    }

    public static PluginConfig config() {
        return plugin.pluginConfig;
    }

    public static boolean isGrace() {
        return plugin != null && plugin.graceEndsAt > System.currentTimeMillis();
    }

    @Override
    public void onEnable() {
        plugin = this;
        pluginConfig = new PluginConfig(this);
        loadRealm();
        stampStartIfNeeded();

        getServer().getMessenger().registerIncomingPluginChannel(this, RealmMessages.CHANNEL, new RealmStatusListener(this));
        getServer().getPluginManager().registerEvents(this, this);

        getLogger().info("FactionsRealm has been enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("FactionsRealm has been disabled!");
    }

    public long getAgeMillis() {
        if (startedAt <= 0L) {
            return 0L;
        }
        return Math.max(0L, System.currentTimeMillis() - startedAt);
    }

    void replyStatus(Player player, String targetServer) {
        if (targetServer == null || targetServer.isEmpty()) {
            return;
        }
        try {
            byte[] payload = RealmMessages.status(game, theme, version, startedAt, graceEndsAt);
            BungeeUtil.forward(CorePlugin.getInstance(), player, targetServer, RealmMessages.CHANNEL, payload);
        } catch (IOException exception) {
            getLogger().log(Level.WARNING, "Failed to write realm status", exception);
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        getServer().getScheduler().runTaskLater(this, () -> replyStatus(player, hubServer), 20L);
    }

    private void loadRealm() {
        hubServer = pluginConfig.getString("hub-server", "hub");
        game = pluginConfig.getString("identity.game", "Factions");
        theme = pluginConfig.getString("identity.theme", "Nature");
        version = pluginConfig.getString("identity.version", "1.8.9");
        startedAt = pluginConfig.getLong("map.started-at", 0L);
        int graceHours = pluginConfig.getInt("grace.duration-hours", 24);
        graceEndsAt = startedAt > 0L && graceHours > 0 ? startedAt + graceHours * 3_600_000L : 0L;
    }

    private void stampStartIfNeeded() {
        if (startedAt > 0L) {
            return;
        }
        startedAt = System.currentTimeMillis();
        pluginConfig.raw().set("map.started-at", startedAt);
        pluginConfig.save();
        int graceHours = pluginConfig.getInt("grace.duration-hours", 24);
        graceEndsAt = graceHours > 0 ? startedAt + graceHours * 3_600_000L : 0L;
        getLogger().info("Stamped map start at " + startedAt);
    }
}

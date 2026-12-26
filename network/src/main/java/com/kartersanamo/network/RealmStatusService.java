package com.kartersanamo.network;

import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.connection.Server;
import net.md_5.bungee.api.event.PluginMessageEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.config.Configuration;
import net.md_5.bungee.config.ConfigurationProvider;
import net.md_5.bungee.config.YamlConfiguration;
import net.md_5.bungee.event.EventHandler;

import java.io.*;
import java.util.logging.Level;

public final class RealmStatusService implements Listener {

    public static final String CHANNEL = "FactionsRealm";
    static final String QUERY = "QUERY";
    static final String STATUS = "STATUS";

    private final NetworkPlugin plugin;
    private volatile byte[] cached;

    public RealmStatusService(NetworkPlugin plugin) {
        this.plugin = plugin;
    }

    private static byte[] statusPayload(String game, String theme, String version, long startedAt, long graceEndsAt)
            throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(bytes);
        out.writeUTF(STATUS);
        out.writeUTF(game);
        out.writeUTF(theme);
        out.writeUTF(version);
        out.writeLong(startedAt);
        out.writeLong(graceEndsAt);
        return bytes.toByteArray();
    }

    private static ProxiedPlayer playerOf(PluginMessageEvent event) {
        if (event.getReceiver() instanceof ProxiedPlayer player) {
            return player;
        }
        if (event.getSender() instanceof ProxiedPlayer player) {
            return player;
        }
        return null;
    }

    public void start() {
        loadCache();
        plugin.getProxy().registerChannel(CHANNEL);
        plugin.getProxy().getPluginManager().registerListener(plugin, this);
    }

    @EventHandler
    public void onPluginMessage(PluginMessageEvent event) {
        if (!CHANNEL.equals(event.getTag()) || event.getData() == null) {
            return;
        }
        event.setCancelled(true);
        ProxiedPlayer player = playerOf(event);
        if (player == null || player.getServer() == null) {
            return;
        }
        try {
            DataInputStream in = new DataInputStream(new ByteArrayInputStream(event.getData()));
            String type = in.readUTF();
            if (STATUS.equals(type)) {
                remember(player.getServer(), event.getData());
                return;
            }
            if (QUERY.equals(type) && cached != null) {
                player.getServer().sendData(CHANNEL, cached);
            }
        } catch (IOException exception) {
            plugin.getLogger().log(Level.WARNING, "Failed to handle realm status message", exception);
        }
    }

    private void remember(Server server, byte[] payload) throws IOException {
        String factionsServer = plugin.config().getString("factions-server", "factions");
        if (!factionsServer.equalsIgnoreCase(server.getInfo().getName())) {
            return;
        }
        cached = payload;
        saveCache(payload);
    }

    private void loadCache() {
        File file = cacheFile();
        if (!file.exists()) {
            return;
        }
        try {
            Configuration yaml = ConfigurationProvider.getProvider(YamlConfiguration.class).load(file);
            cached = statusPayload(
                    yaml.getString("game", "Factions"),
                    yaml.getString("theme", "Nature"),
                    yaml.getString("version", "1.8.9"),
                    yaml.getLong("started-at", 0L),
                    yaml.getLong("grace-ends-at", 0L)
            );
        } catch (IOException exception) {
            plugin.getLogger().log(Level.WARNING, "Failed to load realm cache", exception);
        }
    }

    private void saveCache(byte[] payload) {
        try {
            DataInputStream in = new DataInputStream(new ByteArrayInputStream(payload));
            in.readUTF();
            Configuration yaml = new Configuration();
            yaml.set("game", in.readUTF());
            yaml.set("theme", in.readUTF());
            yaml.set("version", in.readUTF());
            yaml.set("started-at", in.readLong());
            yaml.set("grace-ends-at", in.readLong());
            ConfigurationProvider.getProvider(YamlConfiguration.class).save(yaml, cacheFile());
        } catch (IOException exception) {
            plugin.getLogger().log(Level.WARNING, "Failed to save realm cache", exception);
        }
    }

    private File cacheFile() {
        return new File(plugin.getDataFolder(), "realm-cache.yml");
    }
}

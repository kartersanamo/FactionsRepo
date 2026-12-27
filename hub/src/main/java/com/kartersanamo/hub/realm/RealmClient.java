package com.kartersanamo.hub.realm;

import com.kartersanamo.hub.HubPlugin;
import org.bukkit.entity.Player;
import org.bukkit.plugin.messaging.PluginMessageListener;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.logging.Level;

public final class RealmClient implements PluginMessageListener {

    private static RealmStatus status = RealmStatus.unknown();

    private RealmClient() {
    }

    public static void start(HubPlugin plugin) {
        loadCache(plugin);
        plugin.getServer().getMessenger().registerOutgoingPluginChannel(plugin, RealmMessages.CHANNEL);
        plugin.getServer().getMessenger().registerIncomingPluginChannel(plugin, RealmMessages.CHANNEL, new RealmClient());
        plugin.getServer().getScheduler().runTaskTimer(plugin, RealmClient::request, 40L, 40L);
    }

    public static RealmStatus status() {
        return status;
    }

    public static void request() {
        request(firstOnlinePlayer());
    }

    public static void request(Player player) {
        HubPlugin plugin = HubPlugin.getInstance();
        if (plugin == null || player == null) {
            return;
        }
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(bytes);
            out.writeUTF(RealmMessages.QUERY);
            player.sendPluginMessage(plugin, RealmMessages.CHANNEL, bytes.toByteArray());
        } catch (IOException exception) {
            plugin.getLogger().log(Level.WARNING, "Failed to query factions realm", exception);
        }
    }

    @Override
    public void onPluginMessageReceived(String channel, Player player, byte[] message) {
        if (!RealmMessages.CHANNEL.equals(channel) || message == null) {
            return;
        }
        HubPlugin plugin = HubPlugin.getInstance();
        try {
            DataInputStream in = RealmMessages.open(message);
            if (!RealmMessages.STATUS.equals(in.readUTF())) {
                return;
            }
            RealmStatus next = new RealmStatus(
                    in.readUTF(),
                    in.readUTF(),
                    in.readUTF(),
                    in.readLong(),
                    in.readLong()
            );
            if (!next.equals(status)) {
                status = next;
                saveCache(plugin);
            }
        } catch (IOException exception) {
            if (plugin != null) {
                plugin.getLogger().log(Level.WARNING, "Failed to read realm status", exception);
            }
        }
    }

    private static Player firstOnlinePlayer() {
        HubPlugin plugin = HubPlugin.getInstance();
        if (plugin == null) {
            return null;
        }
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            return player;
        }
        return null;
    }

    private static void loadCache(HubPlugin plugin) {
        status = RealmCacheStore.load();
    }

    private static void saveCache(HubPlugin plugin) {
        if (plugin == null) {
            return;
        }
        RealmCacheStore.save(status);
    }
}

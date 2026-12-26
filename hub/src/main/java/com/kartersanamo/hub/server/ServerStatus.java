package com.kartersanamo.hub.server;

import com.kartersanamo.hub.HubPlugin;
import org.bukkit.entity.Player;
import org.bukkit.plugin.messaging.PluginMessageListener;

import java.io.*;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

public final class ServerStatus implements PluginMessageListener {

    private static final String CHANNEL = "ServerStatus";
    private static final String QUERY = "QUERY";
    private static final String STATUS = "STATUS";
    private static final String ONLINE = "ONLINE";
    private static final String REBOOTING = "REBOOTING";

    private static final Map<String, String> states = new ConcurrentHashMap<>();
    private static final ServerStatus LISTENER = new ServerStatus();

    private ServerStatus() {
    }

    public static void start(HubPlugin plugin) {
        plugin.getServer().getMessenger().registerOutgoingPluginChannel(plugin, CHANNEL);
        plugin.getServer().getMessenger().registerIncomingPluginChannel(plugin, CHANNEL, LISTENER);
        plugin.getServer().getScheduler().runTaskTimer(plugin, ServerStatus::request, 20L, 40L);
    }

    public static String lore(String server) {
        return switch (state(server)) {
            case REBOOTING -> "&c&lREBOOTING";
            case ONLINE -> "&a&lONLINE";
            default -> "&c&lOFFLINE";
        };
    }

    public static boolean isOnline(String server) {
        return ONLINE.equals(state(server));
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
            out.writeUTF(QUERY);
            player.sendPluginMessage(plugin, CHANNEL, bytes.toByteArray());
        } catch (IOException exception) {
            plugin.getLogger().log(Level.WARNING, "Failed to query server status", exception);
        }
    }

    private static String state(String server) {
        if (server == null || server.isEmpty()) {
            return "OFFLINE";
        }
        return states.getOrDefault(server, "OFFLINE");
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

    @Override
    public void onPluginMessageReceived(String channel, Player player, byte[] message) {
        if (!CHANNEL.equals(channel) || message == null) {
            return;
        }
        HubPlugin plugin = HubPlugin.getInstance();
        try {
            DataInputStream in = new DataInputStream(new ByteArrayInputStream(message));
            if (!STATUS.equals(in.readUTF())) {
                return;
            }
            int count = in.readInt();
            Map<String, String> next = new ConcurrentHashMap<>();
            for (int i = 0; i < count; i++) {
                next.put(in.readUTF(), in.readUTF());
            }
            states.clear();
            states.putAll(next);
        } catch (IOException exception) {
            if (plugin != null) {
                plugin.getLogger().log(Level.WARNING, "Failed to read server status", exception);
            }
        }
    }
}

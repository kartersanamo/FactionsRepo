package com.kartersanamo.core.util;

import com.kartersanamo.core.CorePlugin;
import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.messaging.PluginMessageListener;

import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

public final class BungeeUtil implements PluginMessageListener {

    public static final String CHANNEL = "BungeeCord";

    private static final BungeeUtil LISTENER = new BungeeUtil();
    private static final Map<String, Integer> playerCounts = new ConcurrentHashMap<>();

    @Getter
    private static int networkPlayerCount;

    private static volatile List<String> servers = List.of();

    private BungeeUtil() {
    }

    public static void register(Plugin plugin) {
        if (plugin == null) {
            return;
        }
        plugin.getServer().getMessenger().registerOutgoingPluginChannel(plugin, CHANNEL);
        plugin.getServer().getMessenger().registerIncomingPluginChannel(plugin, CHANNEL, LISTENER);
    }

    public static List<String> getServers() {
        return servers;
    }

    public static int getPlayerCount(String server) {
        if (server == null || server.isEmpty()) {
            return 0;
        }
        if ("ALL".equals(server)) {
            return networkPlayerCount;
        }
        return playerCounts.getOrDefault(server, 0);
    }

    public static void refreshPlayerCounts() {
        refreshPlayerCounts(CorePlugin.getInstance());
    }

    public static void refreshPlayerCounts(Plugin plugin) {
        if (plugin == null) {
            return;
        }
        Player player = firstOnlinePlayer(plugin);
        if (player == null) {
            return;
        }
        send(plugin, player, "GetServers");
        send(plugin, player, "PlayerCount", "ALL");
        for (String server : servers) {
            send(plugin, player, "PlayerCount", server);
        }
    }

    public static void requestNetworkPlayerCount() {
        requestPlayerCount("ALL");
    }

    public static void requestPlayerCount(String server) {
        requestPlayerCount(CorePlugin.getInstance(), server);
    }

    public static void requestPlayerCount(Plugin plugin, String server) {
        if (plugin == null || server == null || server.isEmpty()) {
            return;
        }
        Player player = firstOnlinePlayer(plugin);
        if (player == null) {
            return;
        }
        send(plugin, player, "PlayerCount", server);
    }

    public static boolean forward(String targetServer, String channel, byte[] data) {
        return forward(CorePlugin.getInstance(), targetServer, channel, data);
    }

    public static boolean forward(Plugin plugin, String targetServer, String channel, byte[] data) {
        if (plugin == null) {
            return false;
        }
        return forward(plugin, firstOnlinePlayer(plugin), targetServer, channel, data);
    }

    public static boolean forward(Plugin plugin, Player player, String targetServer, String channel, byte[] data) {
        if (plugin == null || player == null || targetServer == null || targetServer.isEmpty()
                || channel == null || channel.isEmpty() || data == null) {
            return false;
        }
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(bytes);
        try {
            out.writeUTF("Forward");
            out.writeUTF(targetServer);
            out.writeUTF(channel);
            out.writeShort(data.length);
            out.write(data);
        } catch (IOException exception) {
            plugin.getLogger().log(Level.WARNING, "Failed to forward BungeeCord plugin message", exception);
            return false;
        }
        player.sendPluginMessage(plugin, CHANNEL, bytes.toByteArray());
        return true;
    }

    public static boolean connect(Player player, String server) {
        return connect(CorePlugin.getInstance(), player, server);
    }

    public static boolean connect(Plugin plugin, Player player, String server) {
        if (plugin == null || player == null || server == null || server.isEmpty()) {
            return false;
        }
        return send(plugin, player, "Connect", server);
    }

    private static void handleGetServers(Player player, String csv) {
        List<String> names = new ArrayList<>();
        if (csv != null && !csv.isEmpty()) {
            for (String server : csv.split(", ")) {
                if (!server.isEmpty()) {
                    names.add(server);
                }
            }
        }
        servers = Collections.unmodifiableList(names);

        Plugin plugin = CorePlugin.getInstance();
        if (plugin == null || player == null) {
            return;
        }
        for (String server : names) {
            send(plugin, player, "PlayerCount", server);
        }
    }

    private static boolean send(Plugin plugin, Player player, String... data) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(bytes);
        try {
            for (String value : data) {
                out.writeUTF(value);
            }
        } catch (IOException exception) {
            plugin.getLogger().log(Level.WARNING, "Failed to send BungeeCord plugin message", exception);
            return false;
        }
        player.sendPluginMessage(plugin, CHANNEL, bytes.toByteArray());
        return true;
    }

    private static Player firstOnlinePlayer(Plugin plugin) {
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
        try {
            DataInputStream in = new DataInputStream(new ByteArrayInputStream(message));
            String subchannel = in.readUTF();
            if ("GetServers".equals(subchannel)) {
                handleGetServers(player, in.readUTF());
                return;
            }
            if (!"PlayerCount".equals(subchannel)) {
                return;
            }
            String server = in.readUTF();
            int count = in.readInt();
            if ("ALL".equals(server)) {
                networkPlayerCount = count;
                return;
            }
            playerCounts.put(server, count);
        } catch (IOException ignored) {
            // Ignore unrelated or malformed BungeeCord messages.
        }
    }
}

package com.kartersanamo.network;

import com.kartersanamo.network.managers.RebootManager;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.event.PluginMessageEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;

import java.io.*;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Level;

public final class ServerStatusService implements Listener {

    public static final String CHANNEL = "ServerStatus";
    static final String QUERY = "QUERY";
    static final String STATUS = "STATUS";
    static final String ONLINE = "ONLINE";
    static final String OFFLINE = "OFFLINE";
    static final String REBOOTING = "REBOOTING";

    private final NetworkPlugin plugin;
    private final RebootManager rebootManager;
    private final Map<String, Boolean> online = new ConcurrentHashMap<>();
    private final AtomicBoolean refreshing = new AtomicBoolean();

    public ServerStatusService(NetworkPlugin plugin, RebootManager rebootManager) {
        this.plugin = plugin;
        this.rebootManager = rebootManager;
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
        plugin.getProxy().registerChannel(CHANNEL);
        plugin.getProxy().getPluginManager().registerListener(plugin, this);
        plugin.getProxy().getScheduler().schedule(plugin, this::refreshOnline, 0, 2, TimeUnit.SECONDS);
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
            if (!QUERY.equals(in.readUTF())) {
                return;
            }
            player.getServer().sendData(CHANNEL, snapshot());
        } catch (IOException exception) {
            plugin.getLogger().log(Level.WARNING, "Failed to answer server status query", exception);
        }
    }

    private void refreshOnline() {
        if (!refreshing.compareAndSet(false, true)) {
            return;
        }
        plugin.getProxy().getScheduler().runAsync(plugin, () -> {
            try {
                plugin.getProxy().getServers().values().parallelStream().forEach(this::ping);
            } finally {
                refreshing.set(false);
            }
        });
    }

    private void ping(ServerInfo server) {
        online.put(server.getName(), MinecraftStatus.isReady(server.getAddress()));
    }

    private byte[] snapshot() throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(bytes);
        out.writeUTF(STATUS);
        Map<String, ServerInfo> servers = plugin.getProxy().getServers();
        out.writeInt(servers.size());
        for (String name : servers.keySet()) {
            out.writeUTF(name);
            out.writeUTF(state(name));
        }
        return bytes.toByteArray();
    }

    private String state(String server) {
        if (rebootManager.isRebooting(server)) {
            return REBOOTING;
        }
        return Boolean.TRUE.equals(online.get(server)) ? ONLINE : OFFLINE;
    }
}

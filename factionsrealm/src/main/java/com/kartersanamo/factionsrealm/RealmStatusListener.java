package com.kartersanamo.factionsrealm;

import org.bukkit.entity.Player;
import org.bukkit.plugin.messaging.PluginMessageListener;

import java.io.DataInputStream;
import java.io.IOException;
import java.util.logging.Level;

final class RealmStatusListener implements PluginMessageListener {

    private final FactionsRealmPlugin plugin;

    RealmStatusListener(FactionsRealmPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void onPluginMessageReceived(String channel, Player player, byte[] message) {
        if (!RealmMessages.CHANNEL.equals(channel) || message == null || player == null) {
            return;
        }
        try {
            DataInputStream in = RealmMessages.open(message);
            if (!RealmMessages.QUERY.equals(in.readUTF())) {
                return;
            }
            String replyTo = in.readUTF();
            plugin.replyStatus(player, replyTo);
        } catch (IOException exception) {
            plugin.getLogger().log(Level.WARNING, "Failed to read realm query", exception);
        }
    }
}

package com.kartersanamo.network.listeners;

import com.kartersanamo.network.NetworkPlugin;
import com.kartersanamo.network.managers.RebootManager;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.ServerPing;
import net.md_5.bungee.api.event.ProxyPingEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;

public class MOTDListener implements Listener {

    private final NetworkPlugin plugin;
    private final RebootManager rebootManager;

    public MOTDListener(NetworkPlugin plugin, RebootManager rebootManager) {
        this.plugin = plugin;
        this.rebootManager = rebootManager;
    }

    @EventHandler
    public void onProxyPing(ProxyPingEvent event) {
        ServerPing response = event.getResponse();
        if (response == null) {
            return;
        }

        String line1 = plugin.config().getString("motd.line-1", "&aLogix");
        String line2 = plugin.config().getString("motd.line-2", "&7%online% online");

        if (!rebootManager.getRestarting().isEmpty()) {
            line2 = plugin.config().getString("motd.restarting", "&cA server is restarting");
        }

        String motd = (line1 + "\n" + line2)
                .replace("%online%", Integer.toString(plugin.getProxy().getOnlineCount()))
                .replace("%max%", Integer.toString(response.getPlayers() == null ? 0 : response.getPlayers().getMax()));

        response.setDescription(ChatColor.translateAlternateColorCodes('&', motd));
    }
}
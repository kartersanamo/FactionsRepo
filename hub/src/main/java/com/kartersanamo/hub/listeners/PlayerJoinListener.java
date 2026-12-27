package com.kartersanamo.hub.listeners;

import com.kartersanamo.core.util.*;
import com.kartersanamo.hub.HubPlugin;
import com.kartersanamo.hub.HubScoreboard;
import com.kartersanamo.hub.HubTab;
import com.kartersanamo.hub.item.HubItems;
import com.kartersanamo.hub.realm.RealmClient;
import com.kartersanamo.hub.server.ServerStatus;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

public class PlayerJoinListener implements Listener {

    private static final String[] WELCOME_MESSAGES = {
            "%p_color%(!) By connecting to %server%, you agree that you are at least 13 years of age, and agree to our %s_color%&nterms of service&r %p_color%and &r%s_color%&nprivacy policy&r%p_color%. (!)",
            "",
            "&f&l&m---------------------------------------",
            "",
            "&fWelcome to %s_color%&l%server%&r&f, %p_color%%player%&f!",
            "Use the compass to select a server to join.",
            "",
            "&f▸ %s_color%&lWEBSITE: &r%p_color%%website%",
            "&f▸ %s_color%&lDISCORD: &r%p_color%%discord%",
            "",
            "&f&l&m---------------------------------------"
    };

    private static void sendWelcome(Player player) {
        for (String line : WELCOME_MESSAGES) {
            String formatted = PlaceholderUtil.replace(
                    line.replace("%player%", player.getDisguisedName()),
                    Brand.placeholders()
            );
            ChatUtil.send(player, ColorUtil.translate(formatted));
        }
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        HubItems.SERVER_SELECTOR.give(event.getPlayer(), 4);
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        sendWelcome(player);

        player.setGameMode(GameMode.ADVENTURE);
        player.setHealth(player.getMaxHealth());
        player.setFoodLevel(20);
        player.setAllowFlight(true); // used for double jump

        player.getInventory().clear();

        HubScoreboard.setScoreboard(player);
        HubTab.update(player);
        HubPlugin.getInstance().getServer().getScheduler().runTaskLater(
                HubPlugin.getInstance(),
                () -> {
                    BungeeUtil.refreshPlayerCounts();
                    RealmClient.request(player);
                    ServerStatus.request(player);
                },
                20L
        );

        HubItems.SERVER_SELECTOR.give(player, 4);
    }
}

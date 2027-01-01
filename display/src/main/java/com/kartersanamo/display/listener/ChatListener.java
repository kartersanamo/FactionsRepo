package com.kartersanamo.display.listener;

import com.kartersanamo.core.util.ColorUtil;
import com.kartersanamo.faction.FactionPlugin;
import com.kartersanamo.rank.RankAPI;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import java.util.ArrayList;
import java.util.List;

public class ChatListener implements Listener {

    private static String format(String factionTag, String rankName, String chatColor, String message) {
        String prefix = factionTag == null || factionTag.isEmpty()
                ? rankName
                : factionTag + " " + rankName;
        return ColorUtil.translate(prefix + " &r&8&l» " + chatColor) + message;
    }

    private static String factionTag(Player speaker, Player viewer) {
        if (speaker == null || !Bukkit.getPluginManager().isPluginEnabled("Faction")) {
            return "";
        }
        FactionPlugin factionPlugin = FactionPlugin.getInstance();
        if (factionPlugin == null || factionPlugin.getFactionSystem() == null) {
            return "";
        }
        return factionPlugin.getFactionSystem().getChatTag(
                speaker.getUniqueId(),
                viewer == null ? null : viewer.getUniqueId()
        );
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        String rankName = RankAPI.getChatName(player);
        String chatColor = "&f"; // todo: support choosing chat color
        String message = event.getMessage();

        List<Player> recipients = new ArrayList<>(event.getRecipients());
        event.setCancelled(true);

        String consoleLine = format(factionTag(player, null), rankName, chatColor, message);
        Bukkit.getConsoleSender().sendMessage(consoleLine);
        Bukkit.getLogger().info(ColorUtil.strip(consoleLine));

        for (Player recipient : recipients) {
            recipient.sendMessage(format(factionTag(player, recipient), rankName, chatColor, message));
        }
    }
}

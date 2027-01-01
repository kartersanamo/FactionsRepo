package com.kartersanamo.display.listener;

import com.kartersanamo.core.util.ColorUtil;
import com.kartersanamo.faction.FactionPlugin;
import com.kartersanamo.faction.model.Faction;
import com.kartersanamo.rank.RankAPI;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

public class ChatListener implements Listener {

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        String formatted = RankAPI.getFormattedName(player);
        Faction faction = FactionPlugin.getInstance()
                .getFactionSystem()
                .getFaction(player.getUniqueId());
        String formattedFac = "&8&l[&r&f" + faction.getName() + "&8&l]";
        String chatColor = "&f"; // todo: support choosing chat color
        String message = event.getMessage().replace("%", "%%");
        event.setFormat(ColorUtil.translate(formattedFac + " " + formatted + "&r&8&l» " + chatColor + message));
    }
}

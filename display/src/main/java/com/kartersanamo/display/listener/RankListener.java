package com.kartersanamo.display.listener;

import com.kartersanamo.display.Nametags;
import com.kartersanamo.rank.event.PlayerRankChangeEvent;
import com.kartersanamo.rank.event.RankReloadEvent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public final class RankListener implements Listener {

    @EventHandler
    public void onRankChange(PlayerRankChangeEvent event) {
        Player player = Bukkit.getPlayer(event.getUniqueId());
        if (player != null) {
            Nametags.apply(player);
        }
        Nametags.refresh();
    }

    @EventHandler
    public void onRankReload(RankReloadEvent event) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            Nametags.apply(player);
        }
        Nametags.refresh();
    }
}

package com.kartersanamo.scoreboard;

import com.kartersanamo.faction.FactionPlugin;
import com.kartersanamo.faction.model.Faction;
import com.kartersanamo.faction.systems.FactionSystem;
import org.bukkit.entity.Player;

import java.util.List;

final class FactionHook {

    private FactionHook() {
    }

    static Sidebar.FactionSnapshot snapshot(Player player) {
        FactionPlugin plugin = FactionPlugin.getInstance();
        if (plugin == null || plugin.getFactionSystem() == null) {
            return null;
        }

        FactionSystem system = plugin.getFactionSystem();
        Faction faction = system.getFaction(player.getUniqueId());
        if (faction == null) {
            return null;
        }

        return new Sidebar.FactionSnapshot(
                faction.getName(),
                faction.getOnlineMembers().size() + faction.getOnlineAlts().size(),
                rank(system, faction)
        );
    }

    private static int rank(FactionSystem system, Faction faction) {
        List<Faction> ranked = system.listFactionsSortedByPoints();
        for (int i = 0; i < ranked.size(); i++) {
            if (ranked.get(i).getId().equals(faction.getId())) {
                return i + 1;
            }
        }
        return ranked.size() + 1;
    }
}

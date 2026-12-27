package com.kartersanamo.faction.commands.faction.economy;

import co.aikar.commands.annotation.Optional;
import co.aikar.commands.annotation.Subcommand;
import com.kartersanamo.faction.commands.FactionSubCommand;
import com.kartersanamo.faction.menu.BasePointsMenu;
import com.kartersanamo.faction.model.Faction;
import com.kartersanamo.faction.model.FactionResult;
import com.kartersanamo.faction.systems.FactionSystem;
import org.bukkit.entity.Player;

public class PointsSubCommand extends FactionSubCommand {
    public PointsSubCommand(FactionSystem factionSystem) { super(factionSystem); }

    @Subcommand("points")
    public void onPoints(Player player, @Optional String factionName, @Optional Integer value) {
        if (value != null) {
            if (!player.hasPermission("factions.admin")) { msg(player, "general.no-permission"); return; }
            FactionResult result = factionSystem.setPoints(factionSystem.getFactionByName(factionName), value);
            switch (result) {
                case SUCCESS:
                    msg(player, "points.set", "faction", factionName, "points", value);
                    break;
                case FACTION_NOT_FOUND:
                    msg(player, "general.faction-not-found");
                    break;
                default:
                    msg(player, "general.could-not");
                    break;
            }
            return;
        }
        if (factionName == null || factionName.isEmpty()) {
            Faction faction = factionSystem.getFaction(player.getUniqueId());
            if (faction != null) {
                msg(player, "points.info", "faction", faction.getName(), "points", Faction.formatPoints(faction.getPoints()));
                if (!faction.hasCorePlaced()) {
                    msg(player, "points.missing-core");
                }
            }
            new BasePointsMenu(factionSystem).openFor(player);
            return;
        }
        Faction faction = factionSystem.getFactionByName(factionName);
        if (faction == null) { msg(player, "general.faction-not-found"); return; }
        msg(player, "points.info", "faction", faction.getName(), "points", Faction.formatPoints(faction.getPoints()));
        if (!faction.hasCorePlaced()) {
            msg(player, "points.missing-core");
        }
    }
}

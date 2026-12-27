package com.kartersanamo.faction.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Subcommand;
import com.kartersanamo.faction.model.Faction;
import com.kartersanamo.faction.systems.FactionSystem;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;

@CommandAlias("factioncore")
@CommandPermission("factions.admin")
public class FactionCoreCommand extends BaseCommand {
    private final FactionSystem factionSystem;

    public FactionCoreCommand(FactionSystem factionSystem) {
        this.factionSystem = factionSystem;
    }

    @Subcommand("view")
    @CommandCompletion("@nothing")
    public void onView(CommandSender sender, String factionName) {
        Faction faction = factionSystem.getFactionByName(factionName);
        if (faction == null) {
            factionSystem.getMessages().send(sender, "general.faction-not-found");
            return;
        }
        if (!faction.hasCorePlaced()) {
            factionSystem.getMessages().send(sender, "core.admin-not-placed", "faction", faction.getName());
            return;
        }
        Location location = factionSystem.getCoreBlockLocation(faction);
        if (location == null) {
            factionSystem.getMessages().send(sender, "core.admin-world-missing", "faction", faction.getName());
            return;
        }
        factionSystem.getMessages().send(sender, "core.admin-view",
                "faction", faction.getName(),
                "world", location.getWorld().getName(),
                "x", location.getBlockX(),
                "y", location.getBlockY(),
                "z", location.getBlockZ());
    }

    @Subcommand("regen")
    @CommandCompletion("@nothing")
    public void onRegen(CommandSender sender, String factionName) {
        Faction faction = factionSystem.getFactionByName(factionName);
        if (faction == null) {
            factionSystem.getMessages().send(sender, "general.faction-not-found");
            return;
        }
        if (!faction.hasCorePlaced()) {
            factionSystem.getMessages().send(sender, "core.admin-not-placed", "faction", faction.getName());
            return;
        }
        if (!factionSystem.restoreCore(faction)) {
            factionSystem.getMessages().send(sender, "core.admin-world-missing", "faction", faction.getName());
            return;
        }
        Location location = factionSystem.getCoreBlockLocation(faction);
        factionSystem.getMessages().send(sender, "core.admin-regen",
                "faction", faction.getName(),
                "world", location.getWorld().getName(),
                "x", location.getBlockX(),
                "y", location.getBlockY(),
                "z", location.getBlockZ());
    }
}

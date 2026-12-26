package com.kartersanamo.faction.commands.faction.admin;

import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Subcommand;
import com.kartersanamo.faction.commands.FactionSubCommand;
import com.kartersanamo.faction.systems.FactionSystem;
import org.bukkit.entity.Player;

public class ReloadSubCommand extends FactionSubCommand {
    public ReloadSubCommand(FactionSystem factionSystem) { super(factionSystem); }

    @Subcommand("reload")
    @CommandPermission("factions.admin")
    public void onReload(Player player) {
        factionSystem.save();
        factionSystem.load();
        msg(player, "admin.reloaded");
    }
}

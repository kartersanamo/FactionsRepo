package com.kartersanamo.faction.commands.faction.claim;

import co.aikar.commands.annotation.Subcommand;
import com.kartersanamo.faction.commands.FactionSubCommand;
import com.kartersanamo.faction.menu.FactionCoreMenu;
import com.kartersanamo.faction.model.Faction;
import com.kartersanamo.faction.model.FactionResult;
import com.kartersanamo.faction.systems.FactionSystem;
import org.bukkit.entity.Player;

public class SetCoreSubCommand extends FactionSubCommand {
    public SetCoreSubCommand(FactionSystem factionSystem) {
        super(factionSystem);
    }

    @Subcommand("setcore")
    public void onSetCore(Player player) {
        FactionResult result = factionSystem.giveCoreItem(player);
        switch (result) {
            case SUCCESS -> {
                msg(player, "core.given");
                msg(player, "core.given-place");
            }
            case NOT_IN_FACTION -> msg(player, "general.not-in-faction");
            case NOT_LEADER -> msg(player, "core.leader-only");
            case CORE_ALREADY_PLACED -> msg(player, "core.already-placed");
            case CORE_NOT_IN_BASE -> msg(player, "core.need-base");
            default -> msg(player, "general.could-not");
        }
    }

    @Subcommand("core")
    public void onCore(Player player) {
        Faction faction = factionSystem.getFaction(player.getUniqueId());
        if (faction == null) {
            msg(player, "general.not-in-faction");
            return;
        }
        if (!faction.hasCorePlaced()) {
            msg(player, "core.not-placed");
            return;
        }
        new FactionCoreMenu(factionSystem, faction).open(player);
    }
}

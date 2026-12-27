package com.kartersanamo.faction.commands.faction.claim;

import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.Optional;
import co.aikar.commands.annotation.Subcommand;
import com.kartersanamo.faction.commands.FactionSubCommand;
import com.kartersanamo.faction.menu.ShieldMenu;
import com.kartersanamo.faction.model.Faction;
import com.kartersanamo.faction.model.FactionResult;
import com.kartersanamo.faction.systems.FactionSystem;
import com.kartersanamo.faction.systems.ShieldService;
import org.bukkit.entity.Player;

public class ShieldSubCommand extends FactionSubCommand {
    public ShieldSubCommand(FactionSystem factionSystem) {
        super(factionSystem);
    }

    @Subcommand("shield")
    @CommandCompletion("12am|1am|2am|3am|4am|5am|6am|7am|8am|9am|10am|11am|12pm|1pm|2pm|3pm|4pm|5pm|6pm|7pm|8pm|9pm|10pm|11pm")
    public void onShield(Player player, @Optional String time) {
        Faction faction = factionSystem.getFaction(player.getUniqueId());
        if (faction == null) {
            msg(player, "general.not-in-faction");
            return;
        }

        ShieldService shields = factionSystem.getShields();
        if (time == null || time.isBlank()) {
            msg(player, "shield.status",
                    "status", shields.statusLabel(faction),
                    "window", shields.factionWindowLabel(faction),
                    "hours", shields.getDurationHours());
            if (shields.waitingForFirstActivation(faction)) {
                msg(player, "shield.waiting", "remaining", shields.delayRemaining(faction));
            }
            new ShieldMenu(factionSystem).openFor(player);
            return;
        }

        FactionResult result = factionSystem.setShieldTime(player, time);
        switch (result) {
            case SUCCESS -> {
                Integer hour = shields.parseHour(time);
                msg(player, "shield.set",
                        "window", hour == null ? time : shields.windowLabel(hour),
                        "delay", shields.getDelayHours(),
                        "remaining", shields.delayRemaining(faction));
                if (faction.getBaseClaimKey() == null) {
                    msg(player, "shield.need-base");
                }
            }
            case NO_PERMISSION -> msg(player, "general.no-permission");
            case INVALID_TIME -> msg(player, "shield.invalid-time");
            default -> msg(player, "general.could-not");
        }
    }
}

package com.kartersanamo.core.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import com.kartersanamo.core.util.MessageUtil;
import org.bukkit.entity.Player;

@CommandAlias("Fly")
@CommandPermission("core.commands.fly")
public class FlyCommand extends BaseCommand {

    @Default
    public void onFly(Player player) {
        boolean inFlight = player.isFlying();

        if (inFlight) {
            player.setFlying(false);
            player.setAllowFlight(false);
            MessageUtil.prefix("You have successfully enabled flight.");
        } else {
            player.setFlying(true);
            player.setAllowFlight(true);
            MessageUtil.prefix("You have successfully disabled flight.");
        }
    }
}

package com.kartersanamo.core.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import com.kartersanamo.core.util.MessageUtil;
import org.bukkit.entity.Player;

@CommandAlias("heal")
@CommandPermission("core.command.heal")
public class HealCommand extends BaseCommand {

    @Default
    public void onHeal(Player player) {
        player.setHealth(player.getMaxHealth());
        player.sendMessage(MessageUtil.prefix("You have been healed!"));
    }
}

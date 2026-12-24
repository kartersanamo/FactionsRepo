package com.kartersanamo.core.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import com.kartersanamo.core.util.MessageUtil;
import org.bukkit.entity.Player;

@CommandAlias("feed")
@CommandPermission("core.command.feed")
public class FeedCommand extends BaseCommand {

    @Default
    public void onFeed(Player player) {
        player.setFoodLevel(20);
        player.setSaturation(20);
        player.sendMessage(MessageUtil.prefix("You have been fed!"));
    }
}

package com.kartersanamo.core.commands.gamemode;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import com.kartersanamo.core.util.MessageUtil;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;

@CommandAlias("gamemode")
@CommandPermission("core.commands.gamemode")
public class GamemodeCommand extends BaseCommand {

    @Default
    @Syntax("<gameMode>")
    @CommandCompletion("@gamemodes")
    public void onGamemode(Player player, GameMode gameMode) {
        player.setGameMode(gameMode);
        player.sendMessage(MessageUtil.prefix("Your gamemode has been updated to %s.", gameMode));
    }
}

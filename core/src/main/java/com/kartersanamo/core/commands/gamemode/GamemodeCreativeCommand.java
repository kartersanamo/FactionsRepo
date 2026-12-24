package com.kartersanamo.core.commands.gamemode;


import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import com.kartersanamo.core.util.MessageUtil;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;

@CommandAlias("gmc")
public class GamemodeCreativeCommand extends BaseCommand {

    @Default
    public void onGamemodeCreative(Player player) {
        player.setGameMode(GameMode.CREATIVE);
        player.sendMessage(MessageUtil.prefix("Your gamemode has been updated to CREATIVE."));
    }
}

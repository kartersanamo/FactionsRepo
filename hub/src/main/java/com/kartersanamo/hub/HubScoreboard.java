package com.kartersanamo.hub;

import com.kartersanamo.core.util.BungeeUtil;
import com.kartersanamo.core.util.ServerBrandingUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Score;
import org.bukkit.scoreboard.ScoreboardManager;

public class HubScoreboard {

    public static void setScoreboard(Player player) {
        ScoreboardManager scoreboardManager = Bukkit.getScoreboardManager();
        org.bukkit.scoreboard.Scoreboard board = scoreboardManager.getNewScoreboard();
        ChatColor primaryColor = ServerBrandingUtil.getPrimaryColor();
        ChatColor secondaryColor = ServerBrandingUtil.getSecondaryColor();

        Objective objective = board.registerNewObjective("hubBoard", "dummy");
        objective.setDisplayName(primaryColor + "" + ChatColor.BOLD + ServerBrandingUtil.getServerName());
        objective.setDisplaySlot(DisplaySlot.SIDEBAR);

        Score line10 = objective.getScore(secondaryColor + "" + ChatColor.BOLD + player.getName());
        Score line9 = objective.getScore(primaryColor + " | Rank: " + ChatColor.WHITE + "Developer");
        Score line8 = objective.getScore(ChatColor.GRAY + "");
        Score line7 = objective.getScore(secondaryColor + "Server " + ChatColor.WHITE + "(" + BungeeUtil.getNetworkPlayerCount() + ")");
        Score line6 = objective.getScore(primaryColor + " | Factions: " + ChatColor.WHITE + BungeeUtil.getPlayerCount("factions"));
        Score line5 = objective.getScore(primaryColor + " | Hub: " + ChatColor.WHITE + BungeeUtil.getPlayerCount("hub"));
        Score line4 = objective.getScore(primaryColor + " | Dev 1: " + ChatColor.WHITE + BungeeUtil.getPlayerCount("dev-1"));
        Score line3 = objective.getScore(primaryColor + " | Dev 2: " + ChatColor.WHITE + BungeeUtil.getPlayerCount("dev-2"));
        Score line2 = objective.getScore(ChatColor.WHITE + "");
        Score line1 = objective.getScore(ChatColor.GRAY + ServerBrandingUtil.getServerIP());
        line10.setScore(10);
        line9.setScore(9);
        line8.setScore(8);
        line7.setScore(7);
        line6.setScore(6);
        line5.setScore(5);
        line4.setScore(4);
        line3.setScore(3);
        line2.setScore(2);
        line1.setScore(1);

        player.setScoreboard(board);
    }
}

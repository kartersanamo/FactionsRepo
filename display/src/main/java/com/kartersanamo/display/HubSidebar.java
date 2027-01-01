package com.kartersanamo.display;

import com.kartersanamo.core.util.Brand;
import com.kartersanamo.core.util.BungeeUtil;
import com.kartersanamo.hub.server.ServerStatus;
import com.kartersanamo.rank.RankAPI;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.*;

final class HubSidebar {

    private static final String OBJECTIVE_NAME = "hubBoard";
    private static final int LINE_COUNT = 10;
    private static final int TEAM_TEXT_LIMIT = 16;
    private static final String[] ENTRIES = {
            null,
            ChatColor.BLACK.toString(),
            ChatColor.DARK_BLUE.toString(),
            ChatColor.DARK_GREEN.toString(),
            ChatColor.DARK_AQUA.toString(),
            ChatColor.DARK_RED.toString(),
            ChatColor.DARK_PURPLE.toString(),
            ChatColor.GOLD.toString(),
            ChatColor.GRAY.toString(),
            ChatColor.DARK_GRAY.toString(),
            ChatColor.BLUE.toString()
    };

    private HubSidebar() {
    }

    static void show(Player player) {
        if (player == null || !player.isOnline()) {
            return;
        }

        Scoreboard board = player.getScoreboard();
        if (isOurBoard(board)) {
            updateLines(player, board);
            return;
        }

        player.setScoreboard(createBoard(player));
    }

    static void update(Player player) {
        if (player == null || !player.isOnline()) {
            return;
        }

        Scoreboard board = player.getScoreboard();
        if (!isOurBoard(board)) {
            show(player);
            return;
        }
        updateLines(player, board);
    }

    static void hide(Player player) {
        if (player == null) {
            return;
        }
        ScoreboardManager manager = Bukkit.getScoreboardManager();
        if (manager != null && isOurBoard(player.getScoreboard())) {
            player.setScoreboard(manager.getMainScoreboard());
        }
    }

    private static boolean isOurBoard(Scoreboard board) {
        ScoreboardManager scoreboardManager = Bukkit.getScoreboardManager();
        if (board == null || scoreboardManager == null || board.equals(scoreboardManager.getMainScoreboard())) {
            return false;
        }
        Objective objective = board.getObjective(OBJECTIVE_NAME);
        return objective != null
                && objective.getDisplaySlot() == DisplaySlot.SIDEBAR
                && board.getTeam(teamName(1)) != null;
    }

    private static Scoreboard createBoard(Player player) {
        ScoreboardManager scoreboardManager = Bukkit.getScoreboardManager();
        Scoreboard board = scoreboardManager.getNewScoreboard();
        ChatColor primaryColor = Brand.getPrimaryColor();

        Objective objective = board.registerNewObjective(OBJECTIVE_NAME, "dummy");
        objective.setDisplayName(primaryColor + "" + ChatColor.BOLD + Brand.getServerName());
        objective.setDisplaySlot(DisplaySlot.SIDEBAR);

        for (int line = 1; line <= LINE_COUNT; line++) {
            String entry = ENTRIES[line];
            Team team = board.registerNewTeam(teamName(line));
            team.addEntry(entry);
            objective.getScore(entry).setScore(line);
        }

        updateLines(player, board);
        return board;
    }

    private static void updateLines(Player player, Scoreboard board) {
        ChatColor primaryColor = Brand.getPrimaryColor();
        ChatColor secondaryColor = Brand.getSecondaryColor();

        setLine(board, 10, secondaryColor + "" + ChatColor.BOLD + player.getName());
        setLine(board, 9, primaryColor + " | Rank: " + ChatColor.WHITE + RankAPI.getDisplayName(player.getUniqueId()));
        setLine(board, 8, ChatColor.GRAY + "");
        setLine(board, 7, secondaryColor + "Server " + ChatColor.WHITE + "(" + BungeeUtil.getNetworkPlayerCount() + ")");
        setLine(board, 6, (ServerStatus.isOnline("factions") ? primaryColor : ChatColor.RED) + " | Factions: " + ChatColor.WHITE + BungeeUtil.getPlayerCount("factions"));
        setLine(board, 5, (ServerStatus.isOnline("hub") ? primaryColor : ChatColor.RED) + " | Hub: " + ChatColor.WHITE + BungeeUtil.getPlayerCount("hub"));
        setLine(board, 4, (ServerStatus.isOnline("dev-1") ? primaryColor : ChatColor.RED) + " | Dev 1: " + ChatColor.WHITE + BungeeUtil.getPlayerCount("dev-1"));
        setLine(board, 3, (ServerStatus.isOnline("dev-2") ? primaryColor : ChatColor.RED) + " | Dev 2: " + ChatColor.WHITE + BungeeUtil.getPlayerCount("dev-2"));
        setLine(board, 2, ChatColor.WHITE + "");
        setLine(board, 1, ChatColor.GRAY + Brand.getServerIP());
    }

    private static void setLine(Scoreboard board, int line, String text) {
        Team team = board.getTeam(teamName(line));
        if (team == null) {
            return;
        }

        String[] parts = splitTeamText(text);
        if (!parts[0].equals(team.getPrefix())) {
            team.setPrefix(parts[0]);
        }
        if (!parts[1].equals(team.getSuffix())) {
            team.setSuffix(parts[1]);
        }
    }

    private static String[] splitTeamText(String text) {
        if (text == null) {
            text = "";
        }
        if (text.length() <= TEAM_TEXT_LIMIT) {
            return new String[]{text, ""};
        }

        int split = TEAM_TEXT_LIMIT;
        while (split > 0) {
            if (text.charAt(split - 1) == ChatColor.COLOR_CHAR) {
                split--;
                continue;
            }

            String prefix = text.substring(0, split);
            String rest = text.substring(split);
            String suffix = rest.charAt(0) == ChatColor.COLOR_CHAR
                    ? rest
                    : ChatColor.getLastColors(prefix) + rest;
            if (suffix.length() <= TEAM_TEXT_LIMIT) {
                return new String[]{prefix, suffix};
            }
            split--;
        }

        return new String[]{text.substring(0, TEAM_TEXT_LIMIT), ""};
    }

    private static String teamName(int line) {
        return "hub" + line;
    }
}

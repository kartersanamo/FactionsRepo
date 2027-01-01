package com.kartersanamo.display;

import com.kartersanamo.rank.Rank;
import com.kartersanamo.rank.RankAPI;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class Nametags {

    private Nametags() {
    }

    public static void apply(Player player) {
        if (player == null || !player.isOnline()) {
            return;
        }
        String formatted = RankAPI.getFormattedName(player);
        player.setDisplayName(formatted);
        player.setPlayerListName(formatted);
    }

    public static void clear(Player player) {
        if (player == null) {
            return;
        }
        player.setDisplayName(player.getName());
        player.setPlayerListName(player.getName());
    }

    public static void refresh() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            apply(player);
        }

        Set<Scoreboard> boards = new HashSet<>();
        Scoreboard main = Bukkit.getScoreboardManager() == null ? null : Bukkit.getScoreboardManager().getMainScoreboard();
        if (main != null) {
            boards.add(main);
        }
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.getScoreboard() != null) {
                boards.add(player.getScoreboard());
            }
        }
        for (Scoreboard board : boards) {
            applyBoard(board);
        }
    }

    private static Team team(Scoreboard board, String name) {
        Team team = board.getTeam(name);
        if (team == null) {
            team = board.registerNewTeam(name);
        }
        return team;
    }

    private static String teamName(int index) {
        return String.format("rk%02d", index);
    }

    private static void applyBoard(Scoreboard board) {
        if (board == null) {
            return;
        }
        List<Rank> ranks = RankAPI.getRanks();
        for (int i = 0; i < ranks.size(); i++) {
            Rank rank = ranks.get(i);
            Team team = team(board, teamName(i));
            team.setPrefix(rank.nametagPrefix());
            team.setSuffix("");
        }

        Set<String> rankTeams = new HashSet<>();
        for (int i = 0; i < ranks.size(); i++) {
            rankTeams.add(teamName(i));
        }

        for (Player player : Bukkit.getOnlinePlayers()) {
            String currentTeam = teamNameFor(player, ranks);
            for (String teamName : rankTeams) {
                Team team = board.getTeam(teamName);
                if (team != null && team.hasEntry(player.getName()) && !teamName.equals(currentTeam)) {
                    team.removeEntry(player.getName());
                }
            }
            if (currentTeam != null) {
                team(board, currentTeam).addEntry(player.getName());
            }
        }
    }

    private static String teamNameFor(Player player, List<Rank> ranks) {
        String rankId = RankAPI.getRank(player.getUniqueId());
        for (int i = 0; i < ranks.size(); i++) {
            if (ranks.get(i).id().equals(rankId)) {
                return teamName(i);
            }
        }
        return ranks.isEmpty() ? null : teamName(0);
    }
}

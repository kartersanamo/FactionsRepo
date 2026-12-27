package com.kartersanamo.rank;

import com.kartersanamo.core.util.ColorUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class RankDisplay {

    private final RankManager rankManager;

    RankDisplay(RankManager rankManager) {
        this.rankManager = rankManager;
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

    public void apply(Player player) {
        if (player == null || !player.isOnline()) {
            return;
        }
        Rank rank = rankManager.rankOf(player.getUniqueId());
        if (rank == null) {
            return;
        }
        String prefix = ColorUtil.translate(rank.prefix());
        String color = ColorUtil.translate(rank.color());
        player.setDisplayName(prefix + color + player.getName() + ChatColor.RESET);
        refreshNametags();
    }

    public void clear(Player player) {
        if (player == null) {
            return;
        }
        player.setDisplayName(player.getName());
        refreshNametags();
    }

    public void refreshNametags() {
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

    public String chatPrefix(Player player) {
        Rank rank = rankManager.rankOf(player.getUniqueId());
        if (rank == null) {
            return "";
        }
        return ColorUtil.translate(rank.prefix() + rank.color());
    }

    private void applyBoard(Scoreboard board) {
        if (board == null) {
            return;
        }
        List<Rank> ranks = rankManager.getRanks();
        for (int i = 0; i < ranks.size(); i++) {
            Rank rank = ranks.get(i);
            Team team = team(board, teamName(i));
            String prefix = ColorUtil.translate(rank.prefix());
            if (prefix != null && prefix.length() > 32) {
                prefix = prefix.substring(0, 32);
            }
            team.setPrefix(prefix == null ? "" : prefix);
            team.setSuffix("");
        }

        Set<String> rankTeams = new HashSet<>();
        for (int i = 0; i < ranks.size(); i++) {
            rankTeams.add(teamName(i));
        }

        for (Player player : Bukkit.getOnlinePlayers()) {
            String currentTeam = teamNameFor(player);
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

    private String teamNameFor(Player player) {
        String rankId = rankManager.getRank(player.getUniqueId());
        List<Rank> ranks = rankManager.getRanks();
        for (int i = 0; i < ranks.size(); i++) {
            if (ranks.get(i).id().equals(rankId)) {
                return teamName(i);
            }
        }
        return ranks.isEmpty() ? null : teamName(0);
    }
}

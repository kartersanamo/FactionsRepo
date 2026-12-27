package com.kartersanamo.scoreboard;

import com.kartersanamo.core.util.Brand;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.*;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class Sidebar {

    private static final String OBJECTIVE_NAME = "facBoard";
    private static final int LINE_COUNT = 12;
    private static final int TEAM_TEXT_LIMIT = 16;
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("h:mm:ss a | MM/dd/yy", Locale.US)
                    .withZone(com.kartersanamo.core.util.TimeUtil.timezone());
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
            ChatColor.BLUE.toString(),
            ChatColor.GREEN.toString(),
            ChatColor.AQUA.toString()
    };

    private Sidebar() {
    }

    static void show(Player player) {
        if (player == null || !player.isOnline()) {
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
        ScoreboardManager manager = Bukkit.getScoreboardManager();
        if (board == null || manager == null || board.equals(manager.getMainScoreboard())) {
            return false;
        }
        Objective objective = board.getObjective(OBJECTIVE_NAME);
        return objective != null
                && objective.getDisplaySlot() == DisplaySlot.SIDEBAR
                && board.getTeam(teamName(1)) != null;
    }

    private static Scoreboard createBoard(Player player) {
        Scoreboard board = Bukkit.getScoreboardManager().getNewScoreboard();
        Objective objective = board.registerNewObjective(OBJECTIVE_NAME, "dummy");
        objective.setDisplayName(title());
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
        Objective objective = board.getObjective(OBJECTIVE_NAME);
        if (objective != null) {
            String title = title();
            if (!title.equals(objective.getDisplayName())) {
                objective.setDisplayName(title);
            }
        }

        List<String> lines = lines(player);
        for (int i = 0; i < LINE_COUNT; i++) {
            setLine(board, LINE_COUNT - i, lines.get(i));
        }
    }

    private static List<String> lines(Player player) {
        ChatColor primary = Brand.getPrimaryColor();
        ChatColor secondary = Brand.getSecondaryColor();
        ChatColor box = ChatColor.DARK_GRAY;
        List<String> lines = new ArrayList<>(LINE_COUNT);

        lines.add(ChatColor.GRAY + TIME_FORMAT.format(ZonedDateTime.now(com.kartersanamo.core.util.TimeUtil.timezone())));
        lines.add(box + "┌ " + ChatColor.WHITE + player.getName());
        lines.add(box + "│ " + primary + "Money: " + ChatColor.WHITE + compactMoney(money(player)));
        lines.add(box + "│ " + primary + "Gold: " + ChatColor.WHITE + gold(player));
        lines.add(box + "│ " + primary + "KDR: " + ChatColor.WHITE + kdr(player)
                + " " + Brand.getErrorColor() + "(" + deaths(player) + ")");
        lines.add(box + "│ " + primary + "Ping: " + ChatColor.WHITE + ping(player) + "ms "
                + ChatColor.GRAY + "| " + tpsColor() + tps());
        lines.add(box + "└");

        FactionSnapshot faction = faction(player);
        if (faction == null) {
            lines.add(box + "┌ " + primary + "Faction");
            lines.add(box + "│ " + secondary + "Type /f create.");
            lines.add(box + "│ " + secondary + "Or join a faction.");
            lines.add(box + "└");
        } else {
            lines.add(box + "┌ " + primary + faction.name);
            lines.add(box + "│ " + primary + "Online: " + ChatColor.WHITE + faction.online);
            lines.add(box + "│ " + primary + "Rank: " + ChatColor.WHITE + "#" + faction.rank);
            lines.add(box + "└");
        }

        lines.add(ChatColor.GRAY + Brand.getServerIP());
        return lines;
    }

    private static String title() {
        return Brand.getPrimaryColor() + "" + ChatColor.BOLD + realmTitle();
    }

    private static String realmTitle() {
        if (!Bukkit.getPluginManager().isPluginEnabled("FactionsRealm")) {
            return "Factions: " + Brand.getServerName();
        }
        return RealmHook.title();
    }

    private static long money(Player player) {
        if (!Bukkit.getPluginManager().isPluginEnabled("Economy")) {
            return 0L;
        }
        return EconomyHook.balance(player);
    }

    private static long gold(Player player) {
        return 0L;
    }

    private static FactionSnapshot faction(Player player) {
        if (!Bukkit.getPluginManager().isPluginEnabled("Faction")) {
            return null;
        }
        return FactionHook.snapshot(player);
    }

    private static String kdr(Player player) {
        int kills = player.getStatistic(Statistic.PLAYER_KILLS);
        int deaths = player.getStatistic(Statistic.DEATHS);
        double ratio = deaths == 0 ? kills : (double) kills / deaths;
        return String.format(Locale.US, "%.2f", ratio);
    }

    private static int deaths(Player player) {
        return player.getStatistic(Statistic.DEATHS);
    }

    private static int ping(Player player) {
        return Math.max(0, player.spigot().getPing());
    }

    private static String tps() {
        return String.format(Locale.US, "%.1f", Math.min(20.0D, Bukkit.spigot().getTPS()[0]));
    }

    private static ChatColor tpsColor() {
        double tps = Math.min(20.0D, Bukkit.spigot().getTPS()[0]);
        if (tps >= 18.0D) {
            return Brand.getPrimaryColor();
        }
        if (tps >= 15.0D) {
            return ChatColor.YELLOW;
        }
        return Brand.getErrorColor();
    }

    static String compactMoney(long amount) {
        if (amount < 1_000L) {
            return "$" + amount;
        }

        String[] suffixes = {"K", "M", "B", "T", "Q"};
        double value = amount;
        int index = -1;
        while (value >= 1_000D && index < suffixes.length - 1) {
            value /= 1_000D;
            index++;
        }
        return String.format(Locale.US, "$%.2f%s", value, suffixes[index]);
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

        return new String[]{text.substring(0, Math.min(TEAM_TEXT_LIMIT, text.length())), ""};
    }

    private static String teamName(int line) {
        return "sb" + line;
    }

    record FactionSnapshot(String name, int online, int rank) {
    }
}

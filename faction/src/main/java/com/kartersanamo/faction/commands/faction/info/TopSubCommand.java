package com.kartersanamo.faction.commands.faction.info;

import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Optional;
import co.aikar.commands.annotation.Subcommand;
import com.kartersanamo.core.menu.LeaderboardMenu;
import com.kartersanamo.core.util.ItemBuilder;
import com.kartersanamo.faction.commands.FactionSubCommand;
import com.kartersanamo.faction.menu.FTopGUI;
import com.kartersanamo.faction.model.Faction;
import com.kartersanamo.faction.model.FactionPlayer;
import com.kartersanamo.faction.systems.FactionSystem;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class TopSubCommand extends FactionSubCommand {

    private static final int TOP_SIZE = 10;

    public TopSubCommand(FactionSystem factionSystem) {
        super(factionSystem);
    }

    private static ItemStack entry(int rank, Faction faction, String label, String value) {
        FactionPlayer leader = faction.getLeader();
        String leaderName = leader != null ? leader.getName() : "Unknown";
        ItemBuilder builder = new ItemBuilder(Material.SKULL_ITEM)
                .name(rankColor(rank) + "#" + rank + " &f" + faction.getName())
                .lore(
                        "&8",
                        "&7" + label,
                        "&a" + value,
                        "&8",
                        "&7Leader &f" + leaderName,
                        "&7Members &f" + faction.getMainMemberCount(),
                        "&8",
                        "&7Rank &f#" + rank
                );
        if (rank <= 3) {
            builder.glow();
        }

        Player online = leader != null ? leader.getPlayer() : null;
        if (online != null && online.getSkin() != null && !online.getSkin().isEmpty()) {
            builder.texture(online.getSkin());
        } else if (leader != null && leaderName != null && !leaderName.isBlank()) {
            builder.owner(leaderName);
        }
        return builder.build();
    }

    private static String rankColor(int rank) {
        return switch (rank) {
            case 1 -> "&6&l";
            case 2 -> "&7&l";
            case 3 -> "&c&l";
            default -> "&e";
        };
    }

    @Subcommand("top")
    @CommandCompletion("base|pvp|expedition|points|land|power")
    public void onTop(Player player, @Optional @Default String type) {
        if (type == null || type.isBlank()) {
            new FTopGUI(factionSystem).openFor(player);
            return;
        }

        if (type.equalsIgnoreCase("base") || type.equalsIgnoreCase("points")) {
            new FTopGUI(factionSystem, FTopGUI.Board.BASE).openFor(player);
            return;
        }
        if (type.equalsIgnoreCase("pvp")) {
            new FTopGUI(factionSystem, FTopGUI.Board.PVP).openFor(player);
            return;
        }
        if (type.equalsIgnoreCase("expedition") || type.equalsIgnoreCase("expeditions") || type.equalsIgnoreCase("exp")) {
            new FTopGUI(factionSystem, FTopGUI.Board.EXPEDITION).openFor(player);
            return;
        }

        List<Faction> list;
        String label;
        if (type.equalsIgnoreCase("power")) {
            list = factionSystem.listFactionsSortedByPower();
            label = "Power";
        } else {
            list = factionSystem.listFactionsSortedByLand();
            label = "Land";
        }

        LeaderboardMenu menu = new LeaderboardMenu("&a&lTop Factions by " + label);
        int rank = 1;
        for (Faction faction : list) {
            String value = "Power".equals(label) ? String.valueOf(faction.getPower()) : String.valueOf(faction.getLand());
            menu.add(entry(rank, faction, label, value));
            rank++;
            if (rank > TOP_SIZE) {
                break;
            }
        }
        menu.open(player);
    }
}

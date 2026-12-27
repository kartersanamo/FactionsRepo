package com.kartersanamo.economy;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import com.kartersanamo.core.menu.LeaderboardMenu;
import com.kartersanamo.core.util.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

@CommandAlias("baltop|balancetop")
@CommandPermission("economy.commands.baltop")
public class BalTopCommand extends BaseCommand {

    private static final int TOP_SIZE = 10;

    private static ItemStack entry(int rank, EconomyAccount account) {
        ItemBuilder builder = new ItemBuilder(Material.SKULL_ITEM)
                .name(rankColor(rank) + "#" + rank + " &f" + account.name())
                .lore(
                        "&8",
                        "&7Balance",
                        "&a" + Economy.format(account.balance()),
                        "&8",
                        "&7Rank &f#" + rank
                );
        if (rank <= 3) {
            builder.glow();
        }

        Player online = Bukkit.getPlayer(account.uuid());
        if (online != null && online.getSkin() != null && !online.getSkin().isEmpty()) {
            builder.texture(online.getSkin());
        } else {
            builder.owner(account.name());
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

    @Default
    public void onBalTop(Player player) {
        List<EconomyAccount> top = Economy.top(TOP_SIZE);
        LeaderboardMenu menu = new LeaderboardMenu("&a&lBalance Top");
        int rank = 1;
        for (EconomyAccount account : top) {
            menu.add(entry(rank, account));
            rank++;
        }
        menu.open(player);
    }
}

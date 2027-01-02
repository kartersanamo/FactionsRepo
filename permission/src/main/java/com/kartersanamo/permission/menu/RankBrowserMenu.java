package com.kartersanamo.permission.menu;

import com.kartersanamo.core.menu.Menu;
import com.kartersanamo.core.util.ItemBuilder;
import com.kartersanamo.permission.PermissionManager;
import com.kartersanamo.permission.PermissionPlugin;
import com.kartersanamo.rank.Rank;
import com.kartersanamo.rank.RankAPI;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class RankBrowserMenu extends Menu {

    private RankBrowserMenu(Player viewer, int page, String filter) {
        super("perm_ranks", PermChrome.title("&8Ranks &7Permissions"), PermChrome.SIZE);
        PermissionManager manager = PermissionPlugin.getInstance().getPermissionManager();
        PermChrome.fill(this);

        List<Rank> ranks = new ArrayList<>();
        String needle = filter == null ? "" : filter.toLowerCase(Locale.ROOT);
        for (Rank rank : RankAPI.getRanks()) {
            if (needle.isBlank()
                    || rank.id().contains(needle)
                    || rank.displayName().toLowerCase(Locale.ROOT).contains(needle)
                    || rank.group().toLowerCase(Locale.ROOT).contains(needle)) {
                ranks.add(rank);
            }
        }

        int pages = PermChrome.pages(ranks.size());
        int current = PermChrome.clampPage(page, pages);
        setItem(4, new ItemBuilder(Material.BEACON)
                .name("&a&lRanks")
                .lore(
                        "&7" + ranks.size() + " ranks",
                        filter == null || filter.isBlank() ? "&7Showing every rank." : "&7Filter: &f" + filter,
                        "",
                        "&eClick a rank to manage its nodes."
                )
                .glow()
                .build());
        setClickHandler(4, event -> event.setCancelled(true));

        if (ranks.isEmpty()) {
            setItem(22, new ItemBuilder(Material.BARRIER)
                    .name("&cNo ranks found")
                    .lore("&7Try a different search.")
                    .build());
        } else {
            int start = current * PermChrome.CONTENT.length;
            int end = Math.min(start + PermChrome.CONTENT.length, ranks.size());
            Rank viewerRank = RankAPI.rankOf(viewer);
            for (int i = start; i < end; i++) {
                Rank rank = ranks.get(i);
                int slot = PermChrome.CONTENT[i - start];
                boolean self = viewerRank != null && viewerRank.id().equals(rank.id());
                setItem(slot, PermChrome.rankIcon(rank, manager, self));
                setClickHandler(slot, event -> {
                    event.setCancelled(true);
                    PermChrome.click(viewer);
                    RankEditorMenu.show(viewer, rank.id());
                });
            }
        }

        PermChrome.nav(
                this,
                viewer,
                current,
                pages,
                () -> show(viewer, current - 1, filter),
                () -> show(viewer, current + 1, filter),
                () -> PermManagerMenu.show(viewer),
                () -> PermManagerMenu.show(viewer)
        );
    }

    static void show(Player viewer, int page, String filter) {
        new RankBrowserMenu(viewer, page, filter).open(viewer);
    }
}

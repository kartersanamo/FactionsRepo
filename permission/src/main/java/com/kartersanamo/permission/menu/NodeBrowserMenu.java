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
import java.util.Map;

final class NodeBrowserMenu extends Menu {

    private NodeBrowserMenu(Player viewer, int page, String filter) {
        super("perm_nodes", PermChrome.title("&8Permission Nodes"), PermChrome.SIZE);
        PermissionManager manager = PermissionPlugin.getInstance().getPermissionManager();
        PermChrome.fill(this);

        String needle = filter == null ? "" : filter.toLowerCase(Locale.ROOT);
        List<String> nodes = new ArrayList<>();
        for (String node : manager.suggestedNodes()) {
            if (needle.isBlank() || node.contains(needle)) {
                nodes.add(node);
            }
        }
        nodes.sort(String::compareTo);

        int pages = PermChrome.pages(nodes.size());
        int current = PermChrome.clampPage(page, pages);
        setItem(4, new ItemBuilder(Material.BOOK)
                .name("&b&lPermission Catalog")
                .lore(
                        "&7" + nodes.size() + " nodes",
                        filter == null || filter.isBlank() ? "&7Registered and stored nodes." : "&7Filter: &f" + filter,
                        "",
                        "&eClick a node to see every rank."
                )
                .glow()
                .build());
        setClickHandler(4, event -> event.setCancelled(true));

        if (nodes.isEmpty()) {
            setItem(22, new ItemBuilder(Material.BARRIER)
                    .name("&cNo nodes found")
                    .lore("&7Try a different search.")
                    .build());
        } else {
            int start = current * PermChrome.CONTENT.length;
            int end = Math.min(start + PermChrome.CONTENT.length, nodes.size());
            for (int i = start; i < end; i++) {
                String node = nodes.get(i);
                int slot = PermChrome.CONTENT[i - start];
                int grants = 0;
                int denies = 0;
                for (Rank rank : RankAPI.getRanks()) {
                    Map<String, Boolean> own = manager.rankNodes(rank.id());
                    if (!own.containsKey(node)) {
                        continue;
                    }
                    if (Boolean.TRUE.equals(own.get(node))) {
                        grants++;
                    } else {
                        denies++;
                    }
                }
                setItem(slot, new ItemBuilder(grants > 0 ? Material.PAPER : Material.EMPTY_MAP)
                        .name("&f" + node)
                        .lore(
                                "&8&m----------------------",
                                "&7Granted on: &a" + grants + " &7ranks",
                                "&7Denied on: &c" + denies + " &7ranks",
                                "&8&m----------------------",
                                "&eClick to inspect this node."
                        )
                        .build());
                setClickHandler(slot, event -> {
                    event.setCancelled(true);
                    PermChrome.click(viewer);
                    NodeInspectMenu.show(viewer, node, null);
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
        new NodeBrowserMenu(viewer, page, filter).open(viewer);
    }
}

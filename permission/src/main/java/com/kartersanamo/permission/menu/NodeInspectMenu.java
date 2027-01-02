package com.kartersanamo.permission.menu;

import com.kartersanamo.core.menu.Menu;
import com.kartersanamo.core.util.ItemBuilder;
import com.kartersanamo.permission.PermissionCheck;
import com.kartersanamo.permission.PermissionManager;
import com.kartersanamo.permission.PermissionMessages;
import com.kartersanamo.permission.PermissionPlugin;
import com.kartersanamo.rank.Rank;
import com.kartersanamo.rank.RankAPI;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

final class NodeInspectMenu extends Menu {

    private NodeInspectMenu(Player viewer, String node, String focusRank, int page) {
        super("perm_node_inspect", PermChrome.title("&8Node"), PermChrome.SIZE);
        PermissionManager manager = PermissionPlugin.getInstance().getPermissionManager();
        PermChrome.fill(this);

        List<Rank> ranks = new ArrayList<>(RankAPI.getRanks());
        int pages = PermChrome.pages(ranks.size());
        int current = PermChrome.clampPage(page, pages);

        setItem(4, new ItemBuilder(Material.BOOK_AND_QUILL)
                .name("&b&l" + node)
                .lore(
                        "&7Each rank shows own and effective state.",
                        focusRank == null ? "&7No rank focused." : "&7Opened from: &f" + focusRank,
                        "",
                        "&eLeft grant  &cRight deny  &eShift unset",
                        "&7Click a rank icon to open its editor."
                )
                .glow()
                .build());
        setClickHandler(4, event -> event.setCancelled(true));

        int start = current * PermChrome.CONTENT.length;
        int end = Math.min(start + PermChrome.CONTENT.length, ranks.size());
        for (int i = start; i < end; i++) {
            Rank rank = ranks.get(i);
            int slot = PermChrome.CONTENT[i - start];
            Map<String, Boolean> own = manager.rankNodes(rank.id());
            Boolean ownValue = own.containsKey(node) ? own.get(node) : null;
            PermissionCheck check = node.equals("*") || node.endsWith(".*")
                    ? (ownValue == null ? PermissionCheck.unset() : new PermissionCheck(ownValue, rank.id(), node))
                    : manager.checkRank(rank.id(), node);
            setItem(slot, rankNodeIcon(rank, node, ownValue, check, rank.id().equals(focusRank)));
            setClickHandler(slot, event -> {
                event.setCancelled(true);
                handle(viewer, rank.id(), node, focusRank, current, event.getClick());
            });
        }

        PermChrome.nav(
                this,
                viewer,
                current,
                pages,
                () -> show(viewer, node, focusRank, current - 1),
                () -> show(viewer, node, focusRank, current + 1),
                () -> {
                    if (focusRank != null) {
                        RankEditorMenu.show(viewer, focusRank);
                    } else {
                        NodeBrowserMenu.show(viewer, 0, null);
                    }
                },
                () -> PermManagerMenu.show(viewer)
        );
    }

    static void show(Player viewer, String node, String focusRank) {
        show(viewer, node, focusRank, 0);
    }

    static void show(Player viewer, String node, String focusRank, int page) {
        new NodeInspectMenu(viewer, node, focusRank, page).open(viewer);
    }

    private static void handle(Player viewer, String rankId, String node, String focusRank, int page, ClickType click) {
        PermissionManager manager = PermissionPlugin.getInstance().getPermissionManager();
        if (click.isShiftClick() || click.isLeftClick() || click.isRightClick()) {
            boolean mutate = click.isShiftClick() || click.isRightClick() || click.isLeftClick();
            if (mutate && (click.isShiftClick() || click.isRightClick() || (click.isLeftClick() && click != ClickType.LEFT))) {
                // handled below
            }
        }
        if (click == ClickType.DROP || click == ClickType.CONTROL_DROP) {
            RankEditorMenu.show(viewer, rankId);
            return;
        }
        boolean ok;
        if (click.isShiftClick()) {
            ok = manager.take(rankId, node);
            message(viewer, ok, "Removed " + node + " from " + rankId + ".", rankId + " does not have " + node + " set.");
        } else if (click.isRightClick()) {
            ok = manager.deny(rankId, node);
            message(viewer, ok, "Denied " + node + " on " + rankId + ".", "Could not deny " + node + " on " + rankId + ".");
        } else if (click.isLeftClick()) {
            ok = manager.give(rankId, node);
            message(viewer, ok, "Granted " + node + " to " + rankId + ".", "Could not grant " + node + " to " + rankId + ".");
        } else {
            RankEditorMenu.show(viewer, rankId);
            return;
        }
        show(viewer, node, focusRank, page);
    }

    private static void message(Player viewer, boolean ok, String success, String error) {
        if (ok) {
            PermChrome.success(viewer);
            PermissionMessages.success(viewer, success);
        } else {
            PermChrome.fail(viewer);
            PermissionMessages.error(viewer, error);
        }
    }

    private static org.bukkit.inventory.ItemStack rankNodeIcon(
            Rank rank,
            String node,
            Boolean own,
            PermissionCheck check,
            boolean focus
    ) {
        String ownLine = own == null ? "&7unset" : own ? "&agranted" : "&cdenied";
        ItemBuilder builder = new ItemBuilder(rank.material() == null ? Material.PAPER : rank.material())
                .name(rank.color() + "&l" + rank.displayName())
                .lore(
                        "&8&m----------------------",
                        "&7Node: &f" + node,
                        "&7Own: " + ownLine,
                        "&7Effective: " + PermChrome.checkLine(check),
                        check != null && check.isSet()
                                ? "&7Source: &f" + check.sourceRank() + " &8/ &f" + check.matchedNode()
                                : "&7Source: &8none",
                        "&8&m----------------------",
                        "&eLeft grant  &cRight deny",
                        "&eShift unset  &7Drop opens rank"
                );
        if (focus || Boolean.TRUE.equals(own) || (check != null && check.allowed())) {
            builder.glow();
        }
        return builder.build();
    }

    private static String trim(String node) {
        return node.length() <= 24 ? node : node.substring(0, 24);
    }
}

package com.kartersanamo.permission.menu;

import com.kartersanamo.core.menu.Menu;
import com.kartersanamo.core.util.ItemBuilder;
import com.kartersanamo.permission.PermissionCheck;
import com.kartersanamo.permission.PermissionManager;
import com.kartersanamo.permission.PermissionMessages;
import com.kartersanamo.permission.PermissionPlugin;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

final class RankNodesMenu extends Menu {

    private RankNodesMenu(Player viewer, String rankId, int page, boolean effectiveView, String filter) {
        super("perm_rank_nodes", PermChrome.title("&8" + rankId + (effectiveView ? " &7full" : " &7nodes")), PermChrome.SIZE);
        PermissionManager manager = PermissionPlugin.getInstance().getPermissionManager();
        PermChrome.fill(this);

        Map<String, Boolean> own = manager.rankNodes(rankId);
        Map<String, Boolean> source = effectiveView ? manager.effectiveNodes(rankId) : own;
        String needle = filter == null ? "" : filter.toLowerCase(Locale.ROOT);
        List<String> nodes = new ArrayList<>();
        source.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(Map.Entry::getKey)
                .filter(node -> needle.isBlank() || node.contains(needle))
                .forEach(nodes::add);

        int pages = PermChrome.pages(nodes.size());
        int current = PermChrome.clampPage(page, pages);
        setItem(4, new ItemBuilder(effectiveView ? Material.ENDER_CHEST : Material.CHEST)
                .name((effectiveView ? "&b&lEffective Nodes" : "&a&lOwn Nodes") + " &8- &f" + rankId)
                .lore(
                        "&7Showing &f" + nodes.size() + " &7nodes",
                        filter == null || filter.isBlank() ? "&7No filter." : "&7Filter: &f" + filter,
                        "",
                        "&eLeft-Click grant  &cRight-Click deny",
                        "&eShift-Click unset  &7Drop to inspect"
                )
                .glow()
                .build());
        setClickHandler(4, event -> event.setCancelled(true));

        if (nodes.isEmpty()) {
            setItem(22, new ItemBuilder(Material.BARRIER)
                    .name("&cNo nodes")
                    .lore("&7This list is empty.", "&7Grant a node from the rank editor.")
                    .build());
        } else {
            int start = current * PermChrome.CONTENT.length;
            int end = Math.min(start + PermChrome.CONTENT.length, nodes.size());
            for (int i = start; i < end; i++) {
                String node = nodes.get(i);
                int slot = PermChrome.CONTENT[i - start];
                Boolean ownValue = own.containsKey(node) ? own.get(node) : null;
                PermissionCheck check = manager.checkRank(rankId, node.equals("*") ? "*" : node);
                if (node.endsWith(".*") || node.equals("*")) {
                    check = ownValue == null
                            ? (source.get(node) == null ? PermissionCheck.unset()
                            : new PermissionCheck(source.get(node), rankId, node))
                            : new PermissionCheck(ownValue, rankId, node);
                }
                setItem(slot, PermChrome.nodeIcon(node, ownValue, check));
                setClickHandler(slot, event -> {
                    event.setCancelled(true);
                    handleNodeClick(viewer, rankId, node, current, effectiveView, filter, event.getClick());
                });
            }
        }

        PermChrome.nav(
                this,
                viewer,
                current,
                pages,
                () -> show(viewer, rankId, current - 1, effectiveView, filter),
                () -> show(viewer, rankId, current + 1, effectiveView, filter),
                () -> RankEditorMenu.show(viewer, rankId),
                () -> PermManagerMenu.show(viewer)
        );
    }

    static void show(Player viewer, String rankId, int page, boolean effectiveView, String filter) {
        new RankNodesMenu(viewer, rankId, page, effectiveView, filter).open(viewer);
    }

    private static void handleNodeClick(
            Player viewer,
            String rankId,
            String node,
            int page,
            boolean effectiveView,
            String filter,
            ClickType click
    ) {
        PermissionManager manager = PermissionPlugin.getInstance().getPermissionManager();
        if (click == ClickType.DROP || click == ClickType.CONTROL_DROP) {
            PermChrome.click(viewer);
            NodeInspectMenu.show(viewer, node, rankId);
            return;
        }
        boolean ok;
        if (click.isShiftClick()) {
            ok = manager.take(rankId, node);
            if (ok) {
                PermissionMessages.success(viewer, "Removed " + node + " from " + rankId + ".");
            } else {
                PermissionMessages.error(viewer, rankId + " does not have " + node + " set.");
            }
        } else if (click.isRightClick()) {
            ok = manager.deny(rankId, node);
            if (ok) {
                PermissionMessages.success(viewer, "Denied " + node + " on " + rankId + ".");
            } else {
                PermissionMessages.error(viewer, "Could not deny " + node + " on " + rankId + ".");
            }
        } else {
            ok = manager.give(rankId, node);
            if (ok) {
                PermissionMessages.success(viewer, "Granted " + node + " to " + rankId + ".");
            } else {
                PermissionMessages.error(viewer, "Could not grant " + node + " to " + rankId + ".");
            }
        }
        if (ok) {
            PermChrome.success(viewer);
        } else {
            PermChrome.fail(viewer);
        }
        show(viewer, rankId, page, effectiveView, filter);
    }
}

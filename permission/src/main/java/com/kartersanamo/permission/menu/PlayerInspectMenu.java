package com.kartersanamo.permission.menu;

import com.kartersanamo.core.menu.Menu;
import com.kartersanamo.core.util.ItemBuilder;
import com.kartersanamo.permission.PermissionCheck;
import com.kartersanamo.permission.PermissionManager;
import com.kartersanamo.permission.PermissionMessages;
import com.kartersanamo.permission.PermissionPlugin;
import com.kartersanamo.rank.Rank;
import com.kartersanamo.rank.RankAPI;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

final class PlayerInspectMenu extends Menu {

    private PlayerInspectMenu(Player viewer, UUID targetId, int page) {
        super("perm_player", PermChrome.title("&8Player Permissions"), PermChrome.SIZE);
        PermissionPlugin plugin = PermissionPlugin.getInstance();
        PermissionManager manager = plugin.getPermissionManager();
        PermChrome.fill(this);

        String name = RankAPI.resolveName(targetId);
        String rankId = RankAPI.getRank(targetId);
        Rank rank = RankAPI.getRankData(rankId);
        Player online = Bukkit.getPlayer(targetId);
        Map<String, Boolean> effective = manager.effectiveNodes(rankId);
        List<Map.Entry<String, Boolean>> nodes = PermChrome.sorted(effective);

        setItem(4, new ItemBuilder(Material.SKULL_ITEM)
                .data((short) 3)
                .owner(name)
                .name((rank == null ? "&f" : rank.color()) + "&l" + name)
                .lore(
                        "&8&m----------------------",
                        "&7Rank: " + PermChrome.rankLabel(rankId),
                        "&7Status: " + (online == null ? "&7Offline" : "&aOnline"),
                        "&7Effective nodes: &f" + nodes.size(),
                        "&8&m----------------------",
                        "&eClick the rank icon to edit that rank."
                )
                .glow()
                .build());
        setClickHandler(4, event -> event.setCancelled(true));

        setItem(8, new ItemBuilder(rank == null || rank.material() == null ? Material.PAPER : rank.material())
                .name("&a&lEdit Rank Nodes")
                .lore("&7Open the editor for " + PermChrome.rankLabel(rankId) + "&7.", "", "&eClick to manage the rank.")
                .build());
        setClickHandler(8, event -> {
            event.setCancelled(true);
            PermChrome.click(viewer);
            RankEditorMenu.show(viewer, rankId);
        });

        setItem(0, new ItemBuilder(Material.EYE_OF_ENDER)
                .name("&e&lCheck a Node")
                .lore("&7Type a permission to test on this player.", "", "&eClick, then type in chat.")
                .build());
        setClickHandler(0, event -> {
            event.setCancelled(true);
            viewer.closeInventory();
            plugin.getChatInputManager().awaitInput(
                    viewer,
                    PermissionMessages.color("&eType a permission node to check on &f" + name + "&e."),
                    node -> CheckMenu.showPlayer(viewer, targetId, node),
                    () -> show(viewer, targetId)
            );
        });

        int pages = PermChrome.pages(nodes.size());
        int current = PermChrome.clampPage(page, pages);
        if (nodes.isEmpty()) {
            setItem(22, new ItemBuilder(Material.BARRIER)
                    .name("&cNo effective nodes")
                    .lore("&7This player's rank has no stored nodes.", "&7Bukkit defaults and OP may still apply.")
                    .build());
        } else {
            int start = current * PermChrome.CONTENT.length;
            int end = Math.min(start + PermChrome.CONTENT.length, nodes.size());
            for (int i = start; i < end; i++) {
                Map.Entry<String, Boolean> entry = nodes.get(i);
                int slot = PermChrome.CONTENT[i - start];
                String node = entry.getKey();
                PermissionCheck check = node.equals("*") || node.endsWith(".*")
                        ? new PermissionCheck(entry.getValue(), rankId, node)
                        : manager.checkPlayer(targetId, node);
                List<String> lore = new ArrayList<>();
                lore.add("&8&m----------------------");
                lore.add("&7Effective: " + (Boolean.TRUE.equals(entry.getValue()) ? "&atrue" : "&cfalse"));
                if (check != null && check.isSet()) {
                    lore.add("&7Source: &f" + check.sourceRank());
                    lore.add("&7Matched: &f" + check.matchedNode());
                }
                if (online != null && !node.contains("*")) {
                    lore.add("&7Live Bukkit: " + (online.hasPermission(node) ? "&atrue" : "&cfalse"));
                }
                lore.add("&8&m----------------------");
                lore.add("&eClick to inspect this node.");
                setItem(slot, new ItemBuilder(Boolean.TRUE.equals(entry.getValue()) ? Material.EMERALD : Material.REDSTONE)
                        .name("&f" + node)
                        .lore(lore)
                        .build());
                setClickHandler(slot, event -> {
                    event.setCancelled(true);
                    PermChrome.click(viewer);
                    NodeInspectMenu.show(viewer, node, rankId);
                });
            }
        }

        PermChrome.nav(
                this,
                viewer,
                current,
                pages,
                () -> show(viewer, targetId, current - 1),
                () -> show(viewer, targetId, current + 1),
                () -> PlayerBrowserMenu.show(viewer, 0, null),
                () -> PermManagerMenu.show(viewer)
        );
    }

    static void show(Player viewer, UUID targetId) {
        show(viewer, targetId, 0);
    }

    static void show(Player viewer, UUID targetId, int page) {
        new PlayerInspectMenu(viewer, targetId, page).open(viewer);
    }
}

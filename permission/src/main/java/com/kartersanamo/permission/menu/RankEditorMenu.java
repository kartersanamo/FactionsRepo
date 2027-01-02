package com.kartersanamo.permission.menu;

import com.kartersanamo.core.menu.Menu;
import com.kartersanamo.core.util.ItemBuilder;
import com.kartersanamo.permission.PermissionCalculator;
import com.kartersanamo.permission.PermissionManager;
import com.kartersanamo.permission.PermissionMessages;
import com.kartersanamo.permission.PermissionPlugin;
import com.kartersanamo.rank.Rank;
import com.kartersanamo.rank.RankAPI;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

final class RankEditorMenu extends Menu {

    private RankEditorMenu(Player viewer, String rankId) {
        super("perm_rank_editor", PermChrome.title("&8Edit &7" + rankId), PermChrome.SIZE);
        PermissionPlugin plugin = PermissionPlugin.getInstance();
        PermissionManager manager = plugin.getPermissionManager();
        Rank rank = RankAPI.getRankData(rankId);
        PermChrome.fill(this);

        int own = manager.rankNodes(rankId).size();
        int effective = manager.effectiveNodes(rankId).size();
        setItem(4, PermChrome.rankIcon(rank, manager, true));
        setClickHandler(4, event -> event.setCancelled(true));

        action(viewer, 19, Material.CHEST, "&a&lOwn Nodes",
                "&7Nodes stored directly on this rank.",
                "&7Count: &f" + own,
                "",
                "&eClick to edit own nodes.",
                () -> RankNodesMenu.show(viewer, rankId, 0, false, null));
        action(viewer, 21, Material.ENDER_CHEST, "&b&lEffective Nodes",
                "&7Own nodes plus inherited nodes.",
                "&7Count: &f" + effective,
                "",
                "&eClick to view the full set.",
                () -> RankNodesMenu.show(viewer, rankId, 0, true, null));
        action(viewer, 23, Material.HOPPER, "&d&lInherit Chain",
                chainLore(rankId),
                () -> RankBrowserMenu.show(viewer, 0, null));
        action(viewer, 29, Material.EMERALD, "&a&lGrant Node",
                "&7Type a permission node in chat.",
                "&7Example: &fcore.commands.fly",
                "&7Wildcards: &fplugin.* &7or &f*",
                "",
                "&eClick, then type the node.",
                () -> promptNode(viewer, rankId, true));
        action(viewer, 31, Material.REDSTONE, "&c&lDeny Node",
                "&7Type a permission node to deny.",
                "&7A deny overrides inherited grants",
                "&7when it is more specific.",
                "",
                "&eClick, then type the node.",
                () -> promptNode(viewer, rankId, false));
        action(viewer, 33, Material.NETHER_STAR, "&6&lGrant *",
                "&7Give this rank every permission.",
                "&7Use this for Owner or other",
                "&7full-access staff ranks.",
                "",
                "&eClick to grant *.",
                () -> {
                    if (manager.give(rankId, "*")) {
                        PermChrome.success(viewer);
                        PermissionMessages.success(viewer, "Granted * to " + rankId + ".");
                    } else {
                        PermChrome.fail(viewer);
                        PermissionMessages.error(viewer, "Could not grant * to " + rankId + ".");
                    }
                    show(viewer, rankId);
                });
        action(viewer, 38, Material.EYE_OF_ENDER, "&e&lCheck Node",
                "&7Type a node to test on this rank.",
                "",
                "&eClick, then type the node.",
                () -> {
                    viewer.closeInventory();
                    plugin.getChatInputManager().awaitInput(
                            viewer,
                            PermissionMessages.color("&eType a permission node to check on &f" + rankId + "&e."),
                            node -> CheckMenu.showRank(viewer, rankId, node),
                            () -> show(viewer, rankId)
                    );
                });
        action(viewer, 40, Material.COMPASS, "&3&lSearch Nodes",
                "&7Filter this rank's node lists.",
                "",
                "&eClick, then type in chat.",
                () -> {
                    viewer.closeInventory();
                    plugin.getChatInputManager().awaitInput(
                            viewer,
                            PermissionMessages.color("&eType part of a node to search on &f" + rankId + "&e."),
                            query -> RankNodesMenu.show(viewer, rankId, 0, false, query),
                            () -> show(viewer, rankId)
                    );
                });
        action(viewer, 42, Material.TNT, "&c&lClear Nodes",
                "&7Remove every node stored on this rank.",
                "&7Inherited nodes stay in place.",
                "",
                "&cClick to confirm.",
                () -> new ConfirmMenu(
                        viewer,
                        "&cClear " + rankId + "?",
                        new String[]{
                                "&7This deletes every node stored on",
                                "&f" + rankId + "&7.",
                                "&7Inherited permissions stay."
                        },
                        () -> {
                            if (manager.clear(rankId)) {
                                PermissionMessages.success(viewer, "Cleared permission nodes on " + rankId + ".");
                            } else {
                                PermissionMessages.error(viewer, "Could not clear permissions for " + rankId + ".");
                            }
                            show(viewer, rankId);
                        },
                        () -> show(viewer, rankId)
                ).open(viewer));

        PermChrome.nav(
                this,
                viewer,
                0,
                1,
                () -> {
                },
                () -> {
                },
                () -> RankBrowserMenu.show(viewer, 0, null),
                () -> PermManagerMenu.show(viewer)
        );
    }

    static void show(Player viewer, String rankId) {
        new RankEditorMenu(viewer, rankId).open(viewer);
    }

    private static String[] chainLore(String rankId) {
        List<String> lore = new ArrayList<>();
        lore.add("&7Lowest parent to this rank:");
        lore.add("");
        for (String id : RankAPI.inheritChain(rankId)) {
            lore.add("&8▸ " + PermChrome.rankLabel(id) + " &8(" + id + ")");
        }
        lore.add("");
        lore.add("&eClick to browse ranks.");
        return lore.toArray(String[]::new);
    }

    private void promptNode(Player viewer, String rankId, boolean grant) {
        PermissionPlugin plugin = PermissionPlugin.getInstance();
        viewer.closeInventory();
        plugin.getChatInputManager().awaitInput(
                viewer,
                PermissionMessages.color((grant ? "&aGrant" : "&cDeny") + " &ea node on &f" + rankId + "&e."),
                node -> {
                    if (!PermissionCalculator.validNode(node)) {
                        PermissionMessages.error(viewer, "Invalid permission node '" + node + "'.");
                        show(viewer, rankId);
                        return;
                    }
                    PermissionManager manager = plugin.getPermissionManager();
                    boolean ok = grant ? manager.give(rankId, node) : manager.deny(rankId, node);
                    if (ok) {
                        PermChrome.success(viewer);
                        PermissionMessages.success(viewer, (grant ? "Granted " : "Denied ") + node + " on " + rankId + ".");
                    } else {
                        PermChrome.fail(viewer);
                        PermissionMessages.error(viewer, "Could not update " + node + " on " + rankId + ".");
                    }
                    show(viewer, rankId);
                },
                () -> show(viewer, rankId)
        );
    }

    private void action(Player viewer, int slot, Material material, String name, String[] lore, Runnable click) {
        setItem(slot, new ItemBuilder(material).name(name).lore(lore).build());
        setClickHandler(slot, event -> {
            event.setCancelled(true);
            PermChrome.click(viewer);
            click.run();
        });
    }

    private void action(Player viewer, int slot, Material material, String name, String a, String b, String c, Runnable click) {
        action(viewer, slot, material, name, new String[]{a, b, c}, click);
    }

    private void action(Player viewer, int slot, Material material, String name, String a, String b, String c, String d, Runnable click) {
        action(viewer, slot, material, name, new String[]{a, b, c, d}, click);
    }

    private void action(Player viewer, int slot, Material material, String name, String a, String b, String c, String d, String e, Runnable click) {
        action(viewer, slot, material, name, new String[]{a, b, c, d, e}, click);
    }
}

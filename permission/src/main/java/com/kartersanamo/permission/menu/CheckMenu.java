package com.kartersanamo.permission.menu;

import com.kartersanamo.core.menu.Menu;
import com.kartersanamo.core.util.ItemBuilder;
import com.kartersanamo.permission.*;
import com.kartersanamo.rank.RankAPI;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.UUID;

final class CheckMenu extends Menu {

    private CheckMenu(Player viewer) {
        super("perm_check", PermChrome.title("&8Permission Check"), PermChrome.SIZE);
        PermChrome.fill(this);
        setItem(4, new ItemBuilder(Material.EYE_OF_ENDER)
                .name("&e&lPermission Check")
                .lore(
                        "&7Choose a player or a rank,",
                        "&7then type the node to test.",
                        "",
                        "&7Results show true / false,",
                        "&7the source rank, and the match."
                )
                .glow()
                .build());
        setClickHandler(4, event -> event.setCancelled(true));

        setItem(20, new ItemBuilder(Material.SKULL_ITEM)
                .data((short) 3)
                .name("&d&lCheck a Player")
                .lore("&7Pick a player, then type a node.", "", "&eClick to browse players.")
                .glow()
                .build());
        setClickHandler(20, event -> {
            event.setCancelled(true);
            PermChrome.click(viewer);
            promptPlayer(viewer);
        });

        setItem(22, new ItemBuilder(Material.NAME_TAG)
                .name("&b&lType Player or Rank")
                .lore("&7Type a name, then a node.", "", "&eClick, then type in chat.")
                .build());
        setClickHandler(22, event -> {
            event.setCancelled(true);
            promptAny(viewer);
        });

        setItem(24, new ItemBuilder(Material.BEACON)
                .name("&a&lCheck a Rank")
                .lore("&7Pick a rank, then type a node.", "", "&eClick to browse ranks.")
                .glow()
                .build());
        setClickHandler(24, event -> {
            event.setCancelled(true);
            PermChrome.click(viewer);
            RankBrowserMenu.show(viewer, 0, null);
        });

        setItem(31, new ItemBuilder(Material.SKULL_ITEM)
                .data((short) 3)
                .owner(viewer.getName())
                .name("&6&lCheck Yourself")
                .lore("&7Type a node to test on you.", "", "&eClick, then type in chat.")
                .build());
        setClickHandler(31, event -> {
            event.setCancelled(true);
            promptNodeForPlayer(viewer, viewer.getUniqueId());
        });

        PermChrome.nav(
                this,
                viewer,
                0,
                1,
                () -> {
                },
                () -> {
                },
                () -> PermManagerMenu.show(viewer),
                () -> PermManagerMenu.show(viewer)
        );
    }

    static void show(Player viewer) {
        new CheckMenu(viewer).open(viewer);
    }

    static void showPlayer(Player viewer, UUID targetId, String node) {
        if (!PermissionCalculator.validNode(node)) {
            PermissionMessages.error(viewer, "Invalid permission node '" + node + "'.");
            show(viewer);
            return;
        }
        PermissionManager manager = PermissionPlugin.getInstance().getPermissionManager();
        PermissionCheck check = manager.checkPlayer(targetId, node);
        Player online = Bukkit.getPlayer(targetId);
        new CheckResultMenu(
                viewer,
                RankAPI.resolveName(targetId),
                false,
                node,
                check,
                online == null ? null : online.hasPermission(node),
                () -> PlayerInspectMenu.show(viewer, targetId)
        ).open(viewer);
    }

    static void showRank(Player viewer, String rankId, String node) {
        if (!PermissionCalculator.validNode(node)) {
            PermissionMessages.error(viewer, "Invalid permission node '" + node + "'.");
            RankEditorMenu.show(viewer, rankId);
            return;
        }
        PermissionCheck check = PermissionPlugin.getInstance().getPermissionManager().checkRank(rankId, node);
        new CheckResultMenu(
                viewer,
                rankId,
                true,
                node,
                check,
                null,
                () -> RankEditorMenu.show(viewer, rankId)
        ).open(viewer);
    }

    private static void promptPlayer(Player viewer) {
        PermissionPlugin plugin = PermissionPlugin.getInstance();
        viewer.closeInventory();
        plugin.getChatInputManager().awaitInput(
                viewer,
                PermissionMessages.color("&eType a player name to check."),
                name -> {
                    UUID uuid = RankAPI.resolveUuid(name);
                    if (uuid == null) {
                        PermissionMessages.error(viewer, "Could not find a player named '" + name + "'.");
                        show(viewer);
                        return;
                    }
                    promptNodeForPlayer(viewer, uuid);
                },
                () -> show(viewer)
        );
    }

    private static void promptAny(Player viewer) {
        PermissionPlugin plugin = PermissionPlugin.getInstance();
        viewer.closeInventory();
        plugin.getChatInputManager().awaitInput(
                viewer,
                PermissionMessages.color("&eType a player name or rank id."),
                target -> {
                    if (RankAPI.hasRank(target)) {
                        promptNodeForRank(viewer, RankAPI.resolveId(target));
                        return;
                    }
                    UUID uuid = RankAPI.resolveUuid(target);
                    if (uuid == null) {
                        PermissionMessages.error(viewer, "Unknown rank or player '" + target + "'.");
                        show(viewer);
                        return;
                    }
                    promptNodeForPlayer(viewer, uuid);
                },
                () -> show(viewer)
        );
    }

    private static void promptNodeForPlayer(Player viewer, UUID uuid) {
        PermissionPlugin plugin = PermissionPlugin.getInstance();
        viewer.closeInventory();
        plugin.getChatInputManager().awaitInput(
                viewer,
                PermissionMessages.color("&eType a permission node to check."),
                node -> showPlayer(viewer, uuid, node),
                () -> show(viewer)
        );
    }

    static void promptNodeForRank(Player viewer, String rankId) {
        PermissionPlugin plugin = PermissionPlugin.getInstance();
        viewer.closeInventory();
        plugin.getChatInputManager().awaitInput(
                viewer,
                PermissionMessages.color("&eType a permission node to check on &f" + rankId + "&e."),
                node -> showRank(viewer, rankId, node),
                () -> show(viewer)
        );
    }

    private static final class CheckResultMenu extends Menu {
        private CheckResultMenu(
                Player viewer,
                String target,
                boolean rank,
                String node,
                PermissionCheck check,
                Boolean live,
                Runnable back
        ) {
            super("perm_check_result", PermChrome.title("&8Check Result"), 27);
            for (int slot = 0; slot < 27; slot++) {
                setItem(slot, PermChrome.pane((short) 15));
                setClickHandler(slot, event -> event.setCancelled(true));
            }
            boolean allowed = check != null && check.allowed();
            boolean set = check != null && check.isSet();
            Material wool = !set ? Material.STAINED_GLASS : allowed ? Material.EMERALD_BLOCK : Material.REDSTONE_BLOCK;
            String verdict = !set ? "&7UNSET" : allowed ? "&aTRUE" : "&cFALSE";
            setItem(13, new ItemBuilder(wool)
                    .name(verdict + " &8- &f" + node)
                    .lore(
                            "&8&m----------------------",
                            "&7Target: &f" + target,
                            "&7Type: &f" + (rank ? "Rank" : "Player"),
                            "&7Result: " + verdict,
                            set ? "&7Source: &f" + check.sourceRank() : "&7Source: &8none",
                            set ? "&7Matched: &f" + check.matchedNode() : "&7Matched: &8none",
                            live == null ? "&7Live Bukkit: &8n/a" : "&7Live Bukkit: " + (live ? "&atrue" : "&cfalse"),
                            "&8&m----------------------",
                            "&eClick to go back."
                    )
                    .glow()
                    .build());
            setClickHandler(13, event -> {
                event.setCancelled(true);
                back.run();
            });
            setItem(11, new ItemBuilder(Material.EYE_OF_ENDER)
                    .name("&e&lCheck Another")
                    .lore("&7Start a new permission check.")
                    .build());
            setClickHandler(11, event -> {
                event.setCancelled(true);
                show(viewer);
            });
            setItem(15, new ItemBuilder(Material.NETHER_STAR)
                    .name("&6&lHub")
                    .lore("&7Return to the permission manager.")
                    .glow()
                    .build());
            setClickHandler(15, event -> {
                event.setCancelled(true);
                PermManagerMenu.show(viewer);
            });
        }
    }
}

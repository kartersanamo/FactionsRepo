package com.kartersanamo.permission.menu;

import com.kartersanamo.core.menu.Menu;
import com.kartersanamo.core.util.Brand;
import com.kartersanamo.core.util.ItemBuilder;
import com.kartersanamo.permission.PermissionManager;
import com.kartersanamo.permission.PermissionMessages;
import com.kartersanamo.permission.PermissionPlugin;
import com.kartersanamo.rank.Rank;
import com.kartersanamo.rank.RankAPI;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class PermManagerMenu extends Menu {

    private final PermissionPlugin plugin;
    private final PermissionManager manager;

    PermManagerMenu(PermissionPlugin plugin, PermissionManager manager, Player viewer) {
        super("perm_manager", PermChrome.title("&8" + Brand.getServerName() + " &ePermissions"), PermChrome.SIZE);
        this.plugin = plugin;
        this.manager = manager;
        build(viewer);
    }

    public static void show(Player viewer) {
        PermissionPlugin plugin = PermissionPlugin.getInstance();
        new PermManagerMenu(plugin, plugin.getPermissionManager(), viewer).open(viewer);
    }

    private static ItemStack glow(Material material, String name, String... lore) {
        return new ItemBuilder(material).name(name).lore(lore).glow().build();
    }

    private static ItemStack glow(ItemStack item) {
        return new ItemBuilder(item).glow().build();
    }

    private static int onlineCount() {
        int count = 0;
        for (Player ignored : Bukkit.getOnlinePlayers()) {
            count++;
        }
        return count;
    }

    private void build(Player viewer) {
        PermChrome.fill(this);
        Rank rank = RankAPI.rankOf(viewer);

        setItem(4, new ItemBuilder(Material.NETHER_STAR)
                .name("&6&lPermission Manager")
                .lore(
                        "&8&m----------------------",
                        "&7Your rank: " + (rank == null ? "&fUnknown" : rank.color() + rank.displayName()),
                        "&7Ranks: &f" + RankAPI.getRanks().size(),
                        "&7Known nodes: &f" + manager.suggestedNodes().size(),
                        "&7Online players: &f" + onlineCount(),
                        "&8&m----------------------",
                        "&7Manage every rank, node, player,",
                        "&7and permission check from here."
                )
                .glow()
                .build());
        setClickHandler(4, event -> event.setCancelled(true));

        action(viewer, 11, glow(Material.BEACON, "&a&lRanks",
                        "&7Browse every rank on the ladder.",
                        "&7Grant, deny, inherit, and clear nodes.",
                        "",
                        "&eClick to open rank pages."),
                () -> RankBrowserMenu.show(viewer, 0, null));
        action(viewer, 13, glow(Material.BOOK, "&b&lPermission Nodes",
                        "&7See every registered and stored node.",
                        "&7Click a node to view which ranks have it.",
                        "",
                        "&eClick to open the catalog."),
                () -> NodeBrowserMenu.show(viewer, 0, null));
        action(viewer, 15, glow(new ItemBuilder(Material.SKULL_ITEM).data((short) 3)
                        .name("&d&lPlayers")
                        .lore(
                                "&7Inspect online and stored players.",
                                "&7See rank, effective nodes, and live checks.",
                                "",
                                "&eClick to open player pages."
                        )
                        .build()),
                () -> PlayerBrowserMenu.show(viewer, 0, null));
        action(viewer, 20, glow(Material.EYE_OF_ENDER, "&e&lPermission Checks",
                        "&7Test a node on a player or rank.",
                        "&7Shows true / false, source rank,",
                        "&7and the matched wildcard.",
                        "",
                        "&eClick to start a check."),
                () -> CheckMenu.show(viewer));
        action(viewer, 22, new ItemBuilder(Material.SKULL_ITEM)
                        .data((short) 3)
                        .owner(viewer.getName())
                        .name("&6&lYour Permissions")
                        .lore("&7Open your own player permission page.", "", "&eClick to inspect yourself.")
                        .build(),
                () -> PlayerInspectMenu.show(viewer, viewer.getUniqueId()));
        action(viewer, 24, glow(Material.COMPASS, "&3&lSearch Nodes",
                        "&7Type part of a permission node.",
                        "&7The catalog filters to matching nodes.",
                        "",
                        "&eClick, then type in chat."),
                () -> search(viewer));
        action(viewer, 29, new ItemBuilder(Material.REDSTONE_COMPARATOR)
                        .name("&c&lReload")
                        .lore(
                                "&7Reload Rank config and permission data.",
                                "&7Online players are refreshed.",
                                "",
                                "&eClick to reload."
                        )
                        .build(),
                () -> {
                    plugin.reloadPlugin();
                    PermChrome.success(viewer);
                    PermissionMessages.success(viewer, "Permissions reloaded.");
                    show(viewer);
                });
        info(31, Material.PAPER, "&f&lHow To Use",
                "&eLeft-Click &7a node to grant it.",
                "&eRight-Click &7a node to deny it.",
                "&eShift-Click &7a node to unset it.",
                "",
                "&7Type &fcancel &7to leave chat prompts.",
                "&7Higher ranks inherit lower-rank nodes.");
        info(33, Material.COMMAND, "&6&lChat Commands",
                "&e/perm give <rank> <node>",
                "&e/perm take <rank> <node>",
                "&e/perm deny <rank> <node>",
                "&e/perm check <player|rank> <node>",
                "&e/perm list [rank]",
                "",
                "&7This GUI covers the same tools.");

        setItem(49, new ItemBuilder(Material.BARRIER)
                .name("&c&lClose")
                .lore("&7Close the permission manager.")
                .build());
        setClickHandler(49, event -> {
            event.setCancelled(true);
            viewer.closeInventory();
        });
    }

    private void search(Player viewer) {
        viewer.closeInventory();
        plugin.getChatInputManager().awaitInput(
                viewer,
                PermissionMessages.color("&eType part of a permission node to search."),
                query -> NodeBrowserMenu.show(viewer, 0, query),
                () -> show(viewer)
        );
    }

    private void action(Player viewer, int slot, ItemStack item, Runnable click) {
        setItem(slot, item);
        setClickHandler(slot, event -> {
            event.setCancelled(true);
            PermChrome.click(viewer);
            click.run();
        });
    }

    private void info(int slot, Material material, String name, String... lore) {
        setItem(slot, new ItemBuilder(material).name(name).lore(lore).build());
        setClickHandler(slot, event -> event.setCancelled(true));
    }
}

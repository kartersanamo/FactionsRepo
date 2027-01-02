package com.kartersanamo.permission.menu;

import com.kartersanamo.core.menu.Menu;
import com.kartersanamo.core.util.ItemBuilder;
import com.kartersanamo.permission.PermissionMessages;
import com.kartersanamo.permission.PermissionPlugin;
import com.kartersanamo.rank.Rank;
import com.kartersanamo.rank.RankAPI;
import com.kartersanamo.rank.RankedPlayer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.*;

final class PlayerBrowserMenu extends Menu {

    private PlayerBrowserMenu(Player viewer, int page, String filter) {
        super("perm_players", PermChrome.title("&8Players &7Permissions"), PermChrome.SIZE);
        PermChrome.fill(this);

        List<PlayerEntry> players = collect(filter);
        int pages = PermChrome.pages(players.size());
        int current = PermChrome.clampPage(page, pages);

        setItem(4, new ItemBuilder(Material.SKULL_ITEM)
                .data((short) 3)
                .name("&d&lPlayers")
                .lore(
                        "&7" + players.size() + " players",
                        filter == null || filter.isBlank() ? "&7Online players are listed first." : "&7Filter: &f" + filter,
                        "",
                        "&eClick a player to inspect.",
                        "&eUse search to find someone by name."
                )
                .glow()
                .build());
        setClickHandler(4, event -> event.setCancelled(true));

        setItem(8, new ItemBuilder(Material.COMPASS)
                .name("&3&lSearch Players")
                .lore("&7Type a name or rank.", "", "&eClick, then type in chat.")
                .build());
        setClickHandler(8, event -> {
            event.setCancelled(true);
            PermissionPlugin plugin = PermissionPlugin.getInstance();
            viewer.closeInventory();
            plugin.getChatInputManager().awaitInput(
                    viewer,
                    PermissionMessages.color("&eType a player name or rank to search."),
                    query -> show(viewer, 0, query),
                    () -> show(viewer, current, filter)
            );
        });

        if (players.isEmpty()) {
            setItem(22, new ItemBuilder(Material.BARRIER)
                    .name("&cNo players found")
                    .lore("&7Try a different search.")
                    .build());
        } else {
            int start = current * PermChrome.CONTENT.length;
            int end = Math.min(start + PermChrome.CONTENT.length, players.size());
            for (int i = start; i < end; i++) {
                PlayerEntry entry = players.get(i);
                int slot = PermChrome.CONTENT[i - start];
                Rank rank = RankAPI.getRankData(entry.rankId);
                setItem(slot, new ItemBuilder(Material.SKULL_ITEM)
                        .data((short) 3)
                        .owner(entry.name)
                        .name((rank == null ? "&f" : rank.color()) + entry.name)
                        .lore(
                                "&8&m----------------------",
                                "&7Rank: " + PermChrome.rankLabel(entry.rankId),
                                "&7Status: " + (entry.online ? "&aOnline" : "&7Offline"),
                                "&8&m----------------------",
                                "&eClick to inspect permissions."
                        )
                        .build());
                setClickHandler(slot, event -> {
                    event.setCancelled(true);
                    PermChrome.click(viewer);
                    PlayerInspectMenu.show(viewer, entry.uuid);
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
        new PlayerBrowserMenu(viewer, page, filter).open(viewer);
    }

    private static List<PlayerEntry> collect(String filter) {
        String needle = filter == null ? "" : filter.toLowerCase(Locale.ROOT);
        Map<UUID, PlayerEntry> entries = new LinkedHashMap<>();
        for (Player online : Bukkit.getOnlinePlayers()) {
            String rankId = RankAPI.getRank(online.getUniqueId());
            entries.put(online.getUniqueId(), new PlayerEntry(online.getUniqueId(), online.getName(), rankId, true));
        }
        for (RankedPlayer stored : RankAPI.storedPlayers()) {
            entries.putIfAbsent(
                    stored.uuid(),
                    new PlayerEntry(stored.uuid(), stored.name(), stored.rankId(), false)
            );
        }
        List<PlayerEntry> list = new ArrayList<>();
        for (PlayerEntry entry : entries.values()) {
            if (needle.isBlank()
                    || entry.name.toLowerCase(Locale.ROOT).contains(needle)
                    || (entry.rankId != null && entry.rankId.toLowerCase(Locale.ROOT).contains(needle))) {
                list.add(entry);
            }
        }
        list.sort((left, right) -> {
            if (left.online != right.online) {
                return left.online ? -1 : 1;
            }
            return left.name.compareToIgnoreCase(right.name);
        });
        return list;
    }

    private record PlayerEntry(UUID uuid, String name, String rankId, boolean online) {
    }
}

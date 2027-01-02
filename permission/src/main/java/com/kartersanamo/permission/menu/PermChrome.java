package com.kartersanamo.permission.menu;

import com.kartersanamo.core.menu.Menu;
import com.kartersanamo.core.util.ColorUtil;
import com.kartersanamo.core.util.ItemBuilder;
import com.kartersanamo.core.util.SoundUtil;
import com.kartersanamo.permission.PermissionCheck;
import com.kartersanamo.permission.PermissionManager;
import com.kartersanamo.rank.Rank;
import com.kartersanamo.rank.RankAPI;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

final class PermChrome {

    static final int SIZE = 54;
    static final int[] CONTENT = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34,
            37, 38, 39, 40, 41, 42, 43
    };
    static final int PREV = 45;
    static final int BACK = 48;
    static final int HUB = 49;
    static final int NEXT = 53;

    private PermChrome() {
    }

    static String title(String raw) {
        String translated = ColorUtil.translate(raw);
        return translated.length() <= 32 ? translated : translated.substring(0, 32);
    }

    static ItemStack pane(short data) {
        return new ItemBuilder(Material.STAINED_GLASS_PANE).data(data).name("&8").build();
    }

    static void fill(Menu menu) {
        for (int slot = 0; slot < SIZE; slot++) {
            int column = slot % 9;
            int row = slot / 9;
            boolean border = row == 0 || row == 5 || column == 0 || column == 8;
            menu.setItem(slot, pane(border ? (short) 15 : (short) 7));
            menu.setClickHandler(slot, event -> event.setCancelled(true));
        }
    }

    static void click(Player player) {
        SoundUtil.play(player, Sound.CLICK, 0.6f, 1.2f);
    }

    static void success(Player player) {
        SoundUtil.play(player, Sound.ORB_PICKUP, 0.8f, 1.3f);
    }

    static void fail(Player player) {
        SoundUtil.play(player, Sound.NOTE_BASS, 0.8f, 0.7f);
    }

    static int pages(int count) {
        return Math.max(1, (int) Math.ceil(count / (double) CONTENT.length));
    }

    static int clampPage(int page, int pages) {
        if (page < 0) {
            return 0;
        }
        return Math.min(page, pages - 1);
    }

    static void nav(
            Menu menu,
            Player viewer,
            int page,
            int pages,
            Runnable previous,
            Runnable next,
            Runnable back,
            Runnable hub
    ) {
        if (page > 0) {
            menu.setItem(PREV, new ItemBuilder(Material.ARROW)
                    .name("&e&lPrevious Page")
                    .lore("&7Page &f" + page + " &8/ &f" + pages)
                    .build());
            menu.setClickHandler(PREV, event -> {
                event.setCancelled(true);
                click(viewer);
                previous.run();
            });
        }
        if (page + 1 < pages) {
            menu.setItem(NEXT, new ItemBuilder(Material.ARROW)
                    .name("&e&lNext Page")
                    .lore("&7Page &f" + (page + 2) + " &8/ &f" + pages)
                    .build());
            menu.setClickHandler(NEXT, event -> {
                event.setCancelled(true);
                click(viewer);
                next.run();
            });
        }
        if (back != null) {
            menu.setItem(BACK, new ItemBuilder(Material.WOOD_DOOR)
                    .name("&c&lBack")
                    .lore("&7Return to the previous menu.")
                    .build());
            menu.setClickHandler(BACK, event -> {
                event.setCancelled(true);
                click(viewer);
                back.run();
            });
        }
        menu.setItem(HUB, new ItemBuilder(Material.NETHER_STAR)
                .name("&6&lPermission Manager")
                .lore(
                        "&7Page &f" + (page + 1) + " &8/ &f" + pages,
                        "",
                        "&eClick to return to the hub."
                )
                .glow()
                .build());
        menu.setClickHandler(HUB, event -> {
            event.setCancelled(true);
            click(viewer);
            hub.run();
        });
    }

    static String rankLabel(String rankId) {
        Rank rank = RankAPI.getRankData(rankId);
        if (rank == null) {
            return "&f" + rankId;
        }
        return rank.color() + rank.displayName();
    }

    static ItemStack rankIcon(Rank rank, PermissionManager manager, boolean glow) {
        int own = manager.rankNodes(rank.id()).size();
        int effective = manager.effectiveNodes(rank.id()).size();
        String group = rank.staff() ? "&cStaff" : rank.media() ? "&dMedia" : "&aPlayer";
        ItemBuilder builder = new ItemBuilder(rank.material() == null ? Material.PAPER : rank.material())
                .name(rank.color() + "&l" + rank.displayName())
                .lore(
                        "&8&m----------------------",
                        "&7ID: &f" + rank.id(),
                        "&7Group: " + group,
                        "&7Weight: &f" + rank.weight(),
                        "&7Inherits: &f" + (rank.inherit() == null ? "none" : rank.inherit()),
                        "&8&m----------------------",
                        "&7Own nodes: &f" + own,
                        "&7Effective nodes: &f" + effective,
                        "",
                        "&eClick to manage this rank."
                );
        if (glow) {
            builder.glow();
        }
        return builder.build();
    }

    static ItemStack nodeIcon(String node, Boolean own, PermissionCheck effective) {
        Material material = Material.PAPER;
        String state;
        if (own != null) {
            material = own ? Material.EMERALD : Material.REDSTONE;
            state = own ? "&aGranted on this rank" : "&cDenied on this rank";
        } else if (effective != null && effective.isSet()) {
            material = effective.allowed() ? Material.EMERALD_BLOCK : Material.REDSTONE_BLOCK;
            state = effective.allowed() ? "&aAllowed by inheritance" : "&cDenied by inheritance";
        } else {
            state = "&7Unset";
        }
        List<String> lore = new ArrayList<>();
        lore.add("&8&m----------------------");
        lore.add("&7Node: &f" + node);
        lore.add("&7Status: " + state);
        if (effective != null && effective.isSet()) {
            lore.add("&7Effective: " + (effective.allowed() ? "&atrue" : "&cfalse"));
            lore.add("&7Source: &f" + (effective.sourceRank() == null ? "unknown" : effective.sourceRank()));
            lore.add("&7Matched: &f" + (effective.matchedNode() == null ? node : effective.matchedNode()));
        }
        lore.add("&8&m----------------------");
        lore.add("&eLeft-Click &7grant");
        lore.add("&eRight-Click &7deny");
        lore.add("&eShift-Click &7unset");
        lore.add("&eMiddle / Drop &7inspect");
        ItemBuilder builder = new ItemBuilder(material).name("&f" + node).lore(lore);
        if (Boolean.TRUE.equals(own) || (own == null && effective != null && effective.allowed())) {
            builder.glow();
        }
        return builder.build();
    }

    static String checkLine(PermissionCheck check) {
        if (check == null || !check.isSet()) {
            return "&7unset";
        }
        return check.allowed() ? "&atrue" : "&cfalse";
    }

    static List<Map.Entry<String, Boolean>> sorted(Map<String, Boolean> nodes) {
        return nodes.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .toList();
    }
}

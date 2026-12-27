package com.kartersanamo.core.menu;

import com.kartersanamo.core.util.ColorUtil;
import com.kartersanamo.core.util.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Paginated leaderboard GUI. Plugins add entry items; layout, framing, and paging live here.
 */
public class LeaderboardMenu extends Menu {

    private static final int SIZE = 54;
    private static final int PREVIOUS_SLOT = 45;
    private static final int INFO_SLOT = 49;
    private static final int NEXT_SLOT = 53;
    private static final int[] PODIUM_SLOTS = {13, 21, 23, 28, 29, 30, 31, 32, 33, 34};
    private static final int[] GRID_SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34,
            37, 38, 39, 40, 41, 42, 43
    };

    private final List<ItemStack> entries = new ArrayList<>();
    private int page;

    public LeaderboardMenu(String title) {
        super("leaderboard_menu", ColorUtil.translate(title), SIZE);
    }

    private static ItemStack pane(short data, String name) {
        return new ItemBuilder(Material.STAINED_GLASS_PANE)
                .data(data)
                .name(name)
                .build();
    }

    public LeaderboardMenu add(ItemStack item) {
        if (item != null) {
            entries.add(item);
        }
        return this;
    }

    public LeaderboardMenu add(Material material, String name, String... lore) {
        return add(new ItemBuilder(material)
                .name(name)
                .lore(lore)
                .build());
    }

    @Override
    public void open(Player player) {
        render();
        super.open(player);
    }

    private void render() {
        clear();
        fillFrame();
        if (entries.isEmpty()) {
            setItem(22, new ItemBuilder(Material.BARRIER)
                    .name("&cNo Entries")
                    .lore("&7There is nothing to rank yet.")
                    .build());
            fillNavigation();
            return;
        }

        int pages = pageCount();
        if (page >= pages) {
            page = pages - 1;
        }
        if (page < 0) {
            page = 0;
        }

        int[] slots = layoutSlots();
        int start = page * slots.length;
        int end = Math.min(start + slots.length, entries.size());
        for (int i = start; i < end; i++) {
            setItem(slots[i - start], entries.get(i));
        }
        fillNavigation();
    }

    private void fillFrame() {
        ItemStack filler = pane((short) 15, "&8");
        ItemStack accent = pane((short) 13, "&8");
        for (int slot = 0; slot < SIZE; slot++) {
            setItem(slot, filler);
        }
        setItem(0, accent);
        setItem(8, accent);
        setItem(45, accent);
        setItem(53, accent);
    }

    private void fillNavigation() {
        int pages = Math.max(1, pageCount());
        setItem(INFO_SLOT, new ItemBuilder(Material.NETHER_STAR)
                .name("&aLeaderboard")
                .lore(
                        "&7Page &f" + (page + 1) + "&7/&f" + pages,
                        "&7Entries: &f" + entries.size()
                )
                .glow()
                .build());

        if (page > 0) {
            setItem(PREVIOUS_SLOT, new ItemBuilder(Material.ARROW)
                    .name("&ePrevious Page")
                    .lore("&7Click to go back.")
                    .build());
            setClickHandler(PREVIOUS_SLOT, event -> {
                page--;
                render();
            });
        }

        if (page < pages - 1 && !entries.isEmpty()) {
            setItem(NEXT_SLOT, new ItemBuilder(Material.ARROW)
                    .name("&eNext Page")
                    .lore("&7Click to continue.")
                    .build());
            setClickHandler(NEXT_SLOT, event -> {
                page++;
                render();
            });
        }
    }

    private int[] layoutSlots() {
        return entries.size() <= PODIUM_SLOTS.length ? PODIUM_SLOTS : GRID_SLOTS;
    }

    private int pageCount() {
        if (entries.isEmpty() || entries.size() <= PODIUM_SLOTS.length) {
            return 1;
        }
        return (entries.size() + GRID_SLOTS.length - 1) / GRID_SLOTS.length;
    }
}

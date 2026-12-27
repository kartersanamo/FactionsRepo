package com.kartersanamo.core.menu;

import com.kartersanamo.core.util.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Paginated log viewer. Plugins add entries; paging, layout, and navigation live here.
 */
public class LogMenu extends Menu {

    private static final int SIZE = 54;
    private static final int PAGE_SIZE = 45;
    private static final int PREVIOUS_SLOT = 45;
    private static final int INFO_SLOT = 49;
    private static final int NEXT_SLOT = 53;

    private final List<ItemStack> entries = new ArrayList<>();
    private int page;

    public LogMenu(String title) {
        super("log_menu", title, SIZE);
    }

    public LogMenu add(ItemStack item) {
        if (item != null) {
            entries.add(item);
        }
        return this;
    }

    public LogMenu add(Material material, String name, String... lore) {
        return add(new ItemBuilder(material)
                .name(name)
                .lore(lore)
                .build());
    }

    public LogMenu add(String name, String... lore) {
        return add(Material.PAPER, name, lore);
    }

    @Override
    public void open(Player player) {
        render();
        super.open(player);
    }

    private void render() {
        clear();
        if (entries.isEmpty()) {
            setItem(22, new ItemBuilder(Material.BARRIER)
                    .name("&cNo Logs")
                    .lore("&7There are no logs to display.")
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

        int start = page * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, entries.size());
        int slot = 0;
        for (int i = start; i < end; i++) {
            setItem(slot++, entries.get(i));
        }
        fillNavigation();
    }

    private void fillNavigation() {
        ItemStack filler = new ItemBuilder(Material.STAINED_GLASS_PANE)
                .data((short) 15)
                .name("&8")
                .build();
        for (int slot = PAGE_SIZE; slot < SIZE; slot++) {
            setItem(slot, filler);
        }

        int pages = Math.max(1, pageCount());
        setItem(INFO_SLOT, new ItemBuilder(Material.PAPER)
                .name("&ePage " + (page + 1) + "&7/&e" + pages)
                .lore("&7" + entries.size() + " log" + (entries.size() == 1 ? "" : "s"))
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

    private int pageCount() {
        if (entries.isEmpty()) {
            return 1;
        }
        return (entries.size() + PAGE_SIZE - 1) / PAGE_SIZE;
    }
}

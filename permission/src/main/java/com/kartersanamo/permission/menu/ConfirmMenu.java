package com.kartersanamo.permission.menu;

import com.kartersanamo.core.menu.Menu;
import com.kartersanamo.core.util.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.entity.Player;

final class ConfirmMenu extends Menu {

    ConfirmMenu(Player viewer, String title, String[] lore, Runnable confirm, Runnable cancel) {
        super("perm_confirm", PermChrome.title(title), 27);
        for (int slot = 0; slot < 27; slot++) {
            setItem(slot, PermChrome.pane((short) 15));
            setClickHandler(slot, event -> event.setCancelled(true));
        }
        setItem(4, new ItemBuilder(Material.PAPER).name("&e&lConfirm").lore(lore).build());
        setClickHandler(4, event -> event.setCancelled(true));
        setItem(11, new ItemBuilder(Material.EMERALD_BLOCK)
                .name("&a&lConfirm")
                .lore("&7This cannot be undone from here.", "", "&aClick to continue.")
                .glow()
                .build());
        setClickHandler(11, event -> {
            event.setCancelled(true);
            PermChrome.success(viewer);
            confirm.run();
        });
        setItem(15, new ItemBuilder(Material.REDSTONE_BLOCK)
                .name("&c&lCancel")
                .lore("&7Go back without changing anything.")
                .build());
        setClickHandler(15, event -> {
            event.setCancelled(true);
            PermChrome.click(viewer);
            cancel.run();
        });
    }
}

package com.kartersanamo.hub.menu;

import com.kartersanamo.core.menu.Menu;
import com.kartersanamo.core.util.*;
import com.kartersanamo.hub.realm.RealmClient;
import com.kartersanamo.hub.realm.RealmStatus;
import com.kartersanamo.hub.server.ServerStatus;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

public class ServerSelectorMenu extends Menu {
    private final Player player;
    private final static int FACTIONS_ITEM_SLOT = 4;
    private final static int DEV_1_ITEM_SLOT = 0;
    private final static int DEV_2_ITEM_SLOT = 1;

    public ServerSelectorMenu(Player player) {
        super("server-selector-menu", "Server Selector", 9);
        this.player = player;
        ServerStatus.request(player);
        build();
    }

    private void build() {
        ChatColor primaryColor = Brand.getPrimaryColor();
        ChatColor secondaryColor = Brand.getSecondaryColor();
        RealmStatus realm = RealmClient.status();
        String displayName = primaryColor + realm.game() + ChatColor.GRAY + ": " + secondaryColor + realm.theme()
                + " " + ChatColor.GRAY + "(" + realm.version() + ")";
        String joinFooterLine1 = ChatColor.WHITE + "Click to join " + primaryColor + realm.game() + ChatColor.GRAY + ": " + secondaryColor + realm.theme();
        ItemStack factionsServer = new ItemBuilder(Material.NETHER_STAR)
                .name(displayName)
                .lore("&7",
                        ServerStatus.lore("factions"),
                        "&7",
                        "&fCompete to the top to be the victorious faction",
                        "&fas you discover the wilderness unknown.",
                        "&7",
                        primaryColor + "" + ChatColor.BOLD + "| " + secondaryColor + "Custom Enchants",
                        primaryColor + "" + ChatColor.BOLD + "| " + secondaryColor + "Custom Armor Sets",
                        primaryColor + "" + ChatColor.BOLD + "| " + secondaryColor + "Masks and Pets",
                        primaryColor + "" + ChatColor.BOLD + "| " + secondaryColor + "PVP & Raiding Events",
                        primaryColor + "" + ChatColor.BOLD + "| " + secondaryColor + "Four Crews",
                        primaryColor + "" + ChatColor.BOLD + "| " + secondaryColor + "Competitive Minigames",
                        primaryColor + "" + ChatColor.BOLD + "| " + secondaryColor + "WarZone Bosses",
                        primaryColor + "" + ChatColor.BOLD + "| " + secondaryColor + "Difficult Dungeons",
                        primaryColor + "" + ChatColor.BOLD + "| " + secondaryColor + "Optimized Cannoning",
                        primaryColor + "" + ChatColor.BOLD + "| " + secondaryColor + "Duels and Tournaments",
                        primaryColor + "" + ChatColor.BOLD + "| " + secondaryColor + "Competitive FTop Rewards",
                        "&7",
                        ChatColor.WHITE + "Age: " + TimeUtil.formatAge(realm.startedAt()),
                        "&7",
                        joinFooterLine1,
                        joinFooterLine2("factions"))
                .build();

        setItem(FACTIONS_ITEM_SLOT, factionsServer);
        setClickHandler(FACTIONS_ITEM_SLOT, event -> connectPlayer(event, "factions"));

        if (player.hasPermission("hub.server.dev1")) {
            ItemStack devServer1 = new ItemBuilder(Material.COMPASS)
                    .name(primaryColor + "Dev Server #1" + " " + ChatColor.GRAY + "(" + realm.version() + ")")
                    .lore("&7",
                            ServerStatus.lore("dev-1"),
                            "&7",
                            "&7This is the dev server #1 for factions. The",
                            "&7intended use of this server is for testing",
                            "&7changes and should not be used as a real server.",
                            "&7",
                            joinFooterLine1,
                            joinFooterLine2("dev-1"))
                    .build();
            setItem(DEV_1_ITEM_SLOT, devServer1);
            setClickHandler(DEV_1_ITEM_SLOT, event -> connectPlayer(event, "dev-1"));
        }

        if (player.hasPermission("hub.server.dev2")) {
            ItemStack devServer2 = new ItemBuilder(Material.COMPASS)
                    .name(primaryColor + "Dev Server #2" + " " + ChatColor.GRAY + "(" + realm.version() + ")")
                    .lore("&7",
                            ServerStatus.lore("dev-2"),
                            "&7",
                            "&7This is the dev server #2 for factions. The",
                            "&7intended use of this server is for testing",
                            "&7changes and should not be used as a real server.",
                            "&7",
                            joinFooterLine1,
                            joinFooterLine2("dev-2"))
                    .build();
            setItem(DEV_2_ITEM_SLOT, devServer2);
            setClickHandler(DEV_2_ITEM_SLOT, event -> connectPlayer(event, "dev-2"));
        }
    }

    private String joinFooterLine2(String server) {
        ChatColor secondaryColor = Brand.getSecondaryColor();
        return ChatColor.WHITE + "There's " + secondaryColor + BungeeUtil.getPlayerCount(server) + ChatColor.WHITE + " other players active!";
    }

    private void connectPlayer(InventoryClickEvent event, String server) {
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) {
            event.getWhoClicked().closeInventory();
            return;
        }
        player.closeInventory();
        ChatUtil.send(player, ColorUtil.translate("&aConnecting to " + server + "..."));
        if (!BungeeUtil.connect(player, server)) {
            ChatUtil.send(player, ColorUtil.translate("&2&lHub &8&l|&r &cFailed to connect to " + server + "."));
        }
    }
}

package com.kartersanamo.hub.menu;

import com.kartersanamo.core.menu.Menu;
import com.kartersanamo.core.util.BungeeUtil;
import com.kartersanamo.core.util.ItemBuilder;
import com.kartersanamo.core.util.Brand;
import com.kartersanamo.core.util.TimeUtil;
import com.kartersanamo.hub.HubPlugin;
import com.kartersanamo.hub.realm.RealmClient;
import com.kartersanamo.hub.realm.RealmStatus;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

public class ServerSelectorMenu extends Menu {

    public ServerSelectorMenu() {
        super("server-selector-menu", "Server Selector", 9);
        build();
    }

    private void build() {
        ChatColor primaryColor = Brand.getPrimaryColor();
        ChatColor secondaryColor = Brand.getSecondaryColor();
        RealmStatus realm = RealmClient.status();
        String displayName = primaryColor + realm.game() + ChatColor.GRAY + ": " + secondaryColor + realm.theme()
                + " " + ChatColor.GRAY + "(" + realm.version() + ")";
        ItemStack devServer1 = new ItemBuilder(Material.NETHER_STAR)
                .name(displayName)
                .lore("&7",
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
                        ChatColor.WHITE + "Click to join " + primaryColor + realm.game() + ChatColor.GRAY + ": " + secondaryColor + realm.theme() + " ",
                        ChatColor.WHITE + "There's " + secondaryColor + BungeeUtil.getPlayerCount("factions") + ChatColor.WHITE + " other players active!")
                .build();
        ItemStack devServer2 = new ItemBuilder(Material.COMPASS)
                .name("&aDev Server #2")
                .lore("&7Click to join the Dev Server #2")
                .build();
        setItem(0, devServer1);
        setItem(1, devServer2);
        setClickHandler(0, event -> connectPlayer(event, "dev-1"));
        setClickHandler(1, event -> connectPlayer(event, "dev-2"));
    }

    private void connectPlayer(InventoryClickEvent event, String server) {
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) {
            event.getWhoClicked().closeInventory();
            return;
        }
        player.closeInventory();
        HubPlugin.messages().send(player, "connecting", "%server%", server);
        if (!BungeeUtil.connect(player, server)) {
            HubPlugin.messages().error(player, "connect-failed", "%server%", server);
        }
    }
}

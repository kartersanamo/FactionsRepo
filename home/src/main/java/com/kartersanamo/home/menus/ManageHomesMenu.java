package com.kartersanamo.home.menus;

import com.kartersanamo.core.menu.Menu;
import com.kartersanamo.core.util.ItemBuilder;
import com.kartersanamo.core.util.LocationUtil;
import com.kartersanamo.home.HomeMessages;
import com.kartersanamo.home.HomePlugin;
import com.kartersanamo.home.managers.HomeManager;
import com.kartersanamo.home.models.Home;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ManageHomesMenu extends Menu {

    private final HomeManager homeManager;
    private final Home home;
    private final Player player;

    public ManageHomesMenu(HomeManager homeManager, Home home, Player player) {
        super(
                "manage_home",
                "Home Manager",
                HomePlugin.config().getGuiSize("gui.manage-home.size", 27)
        );
        this.homeManager = homeManager;
        this.home = home;
        this.player = player;
        build();
    }

    private void build() {
        if (home == null) {
            ItemStack nullItem = new ItemBuilder(Material.BARRIER)
                    .name("&c&lERROR")
                    .lore(List.of(
                            "&7Sorry, but this home is corrupted,",
                            "&7invalid, or could not be found.",
                            "&7Please try deleting the home with",
                            "&e/delhome &7and retry. Sorry!"
                    ))
                    .build();
            setItem(13, nullItem);
            return;
        }

        setItem(11, new ItemBuilder(Material.NAME_TAG)
                .name("&6Change Name")
                .lore(List.of(
                        "&eLeft-Click &7here to change",
                        "&7the display name of your home.",
                        " ",
                        "&eCurrent: &7" + home.getDisplayName()
                ))
                .build());
        setClickHandler(11, event -> changeName());

        setItem(12, new ItemBuilder(home.getMaterial())
                .name("&6Change Material")
                .lore(List.of(
                        "&eLeft-Click &7here to change",
                        "&7the material of your home.",
                        " ",
                        "&eCurrent: &7" + home.getMaterial()
                ))
                .build());
        setClickHandler(12, event -> changeMaterial());

        List<String> lore = new ArrayList<>();
        lore.add("&eLeft-Click &7here to change");
        lore.add("&7the lore of your home.");
        lore.add(" ");
        lore.add("&eCurrent:");
        List<String> currentLore = home.getLore();
        if (currentLore == null || currentLore.isEmpty()) {
            lore.add("&7None");
        } else {
            for (String line : currentLore) {
                lore.add("&8> &7" + line);
            }
        }
        setItem(13, new ItemBuilder(Material.PAPER)
                .name("&6Change Lore")
                .lore(lore)
                .build());
        setClickHandler(13, event -> changeLore());

        setItem(14, new ItemBuilder(Material.MAP)
                .name("&6Change Location")
                .lore(List.of(
                        "&eLeft-Click &7here to change",
                        "&7the location of your home.",
                        " ",
                        "&eCurrent: &7" + LocationUtil.format(home.getLocation())
                ))
                .build());
        setClickHandler(14, event -> changeLocation());

        setItem(15, new ItemBuilder(Material.BARRIER)
                .name("&6Delete Home")
                .lore(List.of(
                        "&eLeft-Click &7here to permanently",
                        "&7delete your home.",
                        "&7",
                        "&c&lWARNING: THIS IS IRREVERSIBLE!"
                ))
                .build());
        setClickHandler(15, event -> deleteHome());

        setItem(18, new ItemBuilder(Material.ARROW)
                .name("&c&lGo Back")
                .lore(List.of(
                        "&7Left-Click here to go back",
                        "&7to the previous page"
                ))
                .build());
        setClickHandler(18, event -> backButton());

        setItem(22, new ItemBuilder(Material.BOOK)
                .name("&6Home Information")
                .lore(homeManager.getInformationLines(home))
                .build());
        setClickHandler(22, event -> homeManager.sendInfo(home, player));
    }

    private void changeName() {
        player.closeInventory();
        HomePlugin.getInstance().getChatInputManager().awaitInput(
                player,
                "&ePlease type the new name for your home",
                input -> {
                    String oldName = home.getDisplayName();
                    if (homeManager.isHomeNameCorrectSize(input)) {
                        HomeMessages.error(player, "That is not a valid home name");
                    } else {
                        home.setDisplayName(input);
                        homeManager.update(home);
                        HomeMessages.info(player, "Successfully changed your home's name (" + oldName + " -> " + input + ")");
                        HomePlugin.config().playEffect(player, "effects.rename-home");
                    }
                    new ManageHomesMenu(homeManager, home, player).open(player);
                },
                () -> HomeMessages.error(player, "Name input cancelled")
        );
    }

    private void changeMaterial() {
        player.closeInventory();
        HomePlugin.getInstance().getChatInputManager().awaitInput(
                player,
                "&ePlease type the name of the new material for your home (EX: DIAMOND_BLOCK, GRASS, STONE, etc.)",
                input -> {
                    Material newMaterial = Material.matchMaterial(input);
                    Material oldMaterial = home.getMaterial();
                    if (newMaterial == null) {
                        HomeMessages.error(player, "Failed to grab the material by that name");
                    } else {
                        home.setMaterial(newMaterial);
                        homeManager.update(home);
                        HomeMessages.info(
                                player,
                                "Successfully updated your home's material (" + oldMaterial.name() + " -> " + newMaterial.name() + ")"
                        );
                        HomePlugin.config().playEffect(player, "effects.edit-material");
                    }
                    new ManageHomesMenu(homeManager, home, player).open(player);
                },
                () -> HomeMessages.error(player, "Material input cancelled")
        );
    }

    private void changeLore() {
        player.closeInventory();
        HomePlugin.getInstance().getChatInputManager().awaitInput(
                player,
                "&ePlease enter the new lore for your home (Use | to separate lines)",
                input -> {
                    if (input == null || input.trim().isEmpty()) {
                        HomeMessages.error(player, "Lore cannot be empty");
                        return;
                    }
                    List<String> lore = Arrays.stream(input.split("\\|"))
                            .map(String::trim)
                            .filter(line -> !line.isEmpty())
                            .toList();
                    if (lore.isEmpty()) {
                        HomeMessages.error(player, "Lore must contain at least one line");
                        return;
                    }
                    home.setLore(lore);
                    homeManager.update(home);
                    HomeMessages.info(player, "Successfully updated your home's lore to " + lore.size() + " lines");
                    HomePlugin.config().playEffect(player, "effects.edit-lore");
                    new ManageHomesMenu(homeManager, home, player).open(player);
                },
                () -> HomeMessages.error(player, "Lore input cancelled")
        );
    }

    private void changeLocation() {
        Location oldLocation = home.getLocation();
        home.setLocation(player.getLocation());
        homeManager.update(home);
        new ManageHomesMenu(homeManager, home, player).open(player);
        HomeMessages.info(
                player,
                "Successfully updated your home's location ("
                        + LocationUtil.format(oldLocation) + " -> " + LocationUtil.format(player.getLocation()) + ")"
        );
        HomePlugin.config().playEffect(player, "effects.edit-location");
    }

    private void deleteHome() {
        player.closeInventory();
        HomePlugin.getInstance().getChatInputManager().awaitInput(
                player,
                "&c&lWARNING: Are you sure you want to delete your home? This action is IRREVERSIBLE\n&7Type '&aconfirm&7' to confirm",
                input -> {
                    if (input.equalsIgnoreCase("confirm")) {
                        String name = home.getDisplayName();
                        homeManager.deleteHome(player.getUniqueId(), name);
                        HomeMessages.info(player, "Your home " + name + " has been deleted");
                        HomePlugin.config().playEffect(player, "effects.delete-home");
                        new HomesMenu(homeManager, player).open(player);
                    } else {
                        HomeMessages.error(player, "Home deletion cancelled");
                        new ManageHomesMenu(homeManager, home, player).open(player);
                    }
                },
                () -> HomeMessages.error(player, "Home deletion cancelled")
        );
    }

    private void backButton() {
        player.closeInventory();
        new HomesMenu(homeManager, player).open(player);
    }
}

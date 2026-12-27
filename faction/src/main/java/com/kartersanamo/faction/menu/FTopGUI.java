package com.kartersanamo.faction.menu;

import com.kartersanamo.core.menu.Menu;
import com.kartersanamo.core.util.ColorUtil;
import com.kartersanamo.core.util.ItemBuilder;
import com.kartersanamo.faction.model.Faction;
import com.kartersanamo.faction.model.FactionPlayer;
import com.kartersanamo.faction.systems.FactionSystem;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Minecadia-style faction top GUI. Base points are the main {@code /f top} metric,
 * with dedicated boards for PVP points and expedition points.
 */
public class FTopGUI extends Menu {

    private static final int SIZE = 54;
    private static final String UNKNOWN_TEXTURE =
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYmFkYzA0OGE3Y2U3OGY3ZGFkNzJhMDdkYTI3ZDg1YzA5MTY4ODFlNTUyMmVlZWQxZTNkYWYyMTdhMzhjMWEifX19";
    private static final int[] MAIN_BASE_SLOTS = {10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25};
    private static final int[] LIST_SLOTS = {19, 20, 21, 22, 23, 24, 25, 28, 29, 30, 31, 32, 33, 34};
    private final FactionSystem factionSystem;
    private final Board board;
    public FTopGUI(FactionSystem factionSystem) {
        this(factionSystem, Board.MAIN);
    }

    public FTopGUI(FactionSystem factionSystem, Board board) {
        super("ftop_" + board.name().toLowerCase(), ColorUtil.translate(titleFor(board)), SIZE);
        this.factionSystem = factionSystem;
        this.board = board;
    }

    private static String titleFor(Board board) {
        return switch (board) {
            case BASE -> "Top Base Factions";
            case PVP -> "Top PVP Factions";
            case EXPEDITION -> "Top Expedition Factions";
            default -> "Top Factions";
        };
    }

    private static int rankOf(List<Faction> ranked, Faction faction) {
        for (int i = 0; i < ranked.size(); i++) {
            if (ranked.get(i).getId().equals(faction.getId())) {
                return i + 1;
            }
        }
        return ranked.size() + 1;
    }

    private static String detailLabel(Board type) {
        return switch (type) {
            case PVP -> "PVP";
            case EXPEDITION -> "Expedition";
            default -> "Base Point";
        };
    }

    private static boolean isRightClick(ClickType click) {
        return click == ClickType.RIGHT || click == ClickType.SHIFT_RIGHT;
    }

    private static String colorCode(ChatColor color) {
        return "&" + color.getChar();
    }

    private static ItemStack glass() {
        return new ItemBuilder(Material.STAINED_GLASS_PANE)
                .data((short) 15)
                .name("&8")
                .build();
    }

    private static ItemStack unknownHead() {
        return new ItemBuilder(Material.SKULL_ITEM)
                .name("&f&l???")
                .texture(UNKNOWN_TEXTURE)
                .flag(ItemFlag.HIDE_ATTRIBUTES)
                .build();
    }

    public void openFor(Player player) {
        render(player);
        open(player);
    }

    private void render(Player player) {
        clear();
        fillGlass();
        if (board == Board.MAIN) {
            renderMain(player);
        } else {
            renderList(player);
        }
    }

    private void renderMain(Player player) {
        setItem(4, new ItemBuilder(Material.BOOK)
                .name("&6&lTop Factions")
                .lore(
                        "&fThe top factions can be found below,",
                        "&fsorted by both &aBase Points &fand",
                        "&bPVP Points&f. Base Points are the main",
                        "&f/f top metric."
                )
                .build());

        List<Faction> baseRanked = factionSystem.listFactionsSortedByPoints();
        placeRanked(player, baseRanked, MAIN_BASE_SLOTS, Board.BASE);

        setButton(48, new ItemBuilder(Material.BEACON)
                .name("&a&lBase Points")
                .lore(
                        "&aBase Points &fare the main source of",
                        "&fcompetition. Requires a placed &bFaction Core&f.",
                        "&r",
                        "&fLeft Click &7to view &aBase Points &7information.",
                        "&fShift-Click &7to view the dedicated Base top."
                )
                .build(), event -> {
            if (!(event.getWhoClicked() instanceof Player viewer)) {
                return;
            }
            if (event.getClick() == ClickType.SHIFT_LEFT || event.getClick() == ClickType.SHIFT_RIGHT) {
                new FTopGUI(factionSystem, Board.BASE).openFor(viewer);
                return;
            }
            openBaseInfo(viewer);
        });

        setButton(50, new ItemBuilder(Material.SIGN)
                .name("&b&lPVP Points")
                .lore(
                        "&bPVP Points &fdetermine the best",
                        "&fPvP factions.",
                        "&r",
                        "&fLeft Click &7to view &bPVP Points &7information.",
                        "&fShift-Click &7to view the dedicated PVP top."
                )
                .build(), event -> {
            if (!(event.getWhoClicked() instanceof Player viewer)) {
                return;
            }
            if (event.getClick() == ClickType.SHIFT_LEFT || event.getClick() == ClickType.SHIFT_RIGHT) {
                new FTopGUI(factionSystem, Board.PVP).openFor(viewer);
                return;
            }
            openPvpInfo(viewer);
        });

        setButton(46, new ItemBuilder(Material.COMPASS)
                .name("&3&lExpedition Points")
                .lore(
                        "&3Expedition Points &frank factions",
                        "&fby expedition activity.",
                        "&r",
                        "&fLeft Click &7to view the Expedition top.",
                        "&fRight Click &7to view &3Expedition Points &7information."
                )
                .build(), event -> {
            if (!(event.getWhoClicked() instanceof Player viewer)) {
                return;
            }
            if (isRightClick(event.getClick())) {
                openExpeditionInfo(viewer);
                return;
            }
            new FTopGUI(factionSystem, Board.EXPEDITION).openFor(viewer);
        });

        List<Faction> pvpRanked = factionSystem.listFactionsSortedByPvpPoints();
        for (int i = 0; i < 7; i++) {
            int slot = 37 + i;
            if (i < pvpRanked.size()) {
                placeFaction(player, slot, pvpRanked.get(i), i + 1, Board.PVP);
            } else {
                setItem(slot, unknownHead());
            }
        }

        placeSelf(player, 49, Board.BASE, baseRanked);
    }

    private void renderList(Player player) {
        String boardName = switch (board) {
            case PVP -> "&b&lTop PVP Points Factions";
            case EXPEDITION -> "&3&lTop Expedition Factions";
            default -> "&a&lTop Base Points Factions";
        };
        String sortLabel = switch (board) {
            case PVP -> "&bPVP Points";
            case EXPEDITION -> "&3Expedition Points";
            default -> "&aBase Points";
        };

        setButton(4, new ItemBuilder(Material.BOOK)
                .name(boardName)
                .lore(
                        "&fThe top factions can be found below",
                        "&fsorted by " + sortLabel + "&f.",
                        " ",
                        "&fClick to view the main top factions",
                        "&fmenu sorted by &aBase Points",
                        "&fand &bPVP Points&f."
                )
                .build(), event -> {
            if (event.getWhoClicked() instanceof Player viewer) {
                new FTopGUI(factionSystem, Board.MAIN).openFor(viewer);
            }
        });

        ItemStack infoItem = switch (board) {
            case PVP -> new ItemBuilder(Material.DIAMOND_SWORD)
                    .name("&b&lPVP Points")
                    .lore(
                            "&bPVP Points &fdetermine the best",
                            "&fPvP factions.",
                            "&r",
                            "&fLeft Click &7to view &bPVP Points &7information."
                    )
                    .build();
            case EXPEDITION -> new ItemBuilder(Material.COMPASS)
                    .name("&3&lExpedition Points")
                    .lore(
                            "&3Expedition Points &frank factions",
                            "&fby expedition activity.",
                            "&r",
                            "&fLeft Click &7to view &3Expedition Points &7information."
                    )
                    .build();
            default -> new ItemBuilder(Material.BEACON)
                    .name("&a&lBase Points")
                    .lore(
                            "&aBase Points &fare the main source of",
                            "&fcompetition. Requires a placed &bFaction Core&f.",
                            "&r",
                            "&fLeft Click &7to view &aBase Points &7information."
                    )
                    .build();
        };
        setButton(48, infoItem, event -> {
            if (!(event.getWhoClicked() instanceof Player viewer)) {
                return;
            }
            switch (board) {
                case PVP -> openPvpInfo(viewer);
                case EXPEDITION -> openExpeditionInfo(viewer);
                default -> openBaseInfo(viewer);
            }
        });

        List<Faction> ranked = rankedFor(board);
        placeRanked(player, ranked, LIST_SLOTS, board);
        placeSelf(player, 50, board, ranked);
    }

    private void placeRanked(Player player, List<Faction> ranked, int[] slots, Board type) {
        for (int i = 0; i < slots.length; i++) {
            if (i < ranked.size()) {
                placeFaction(player, slots[i], ranked.get(i), i + 1, type);
            } else {
                setItem(slots[i], unknownHead());
            }
        }
    }

    private void placeSelf(Player player, int slot, Board type, List<Faction> ranked) {
        Faction self = factionSystem.getFaction(player.getUniqueId());
        if (self == null) {
            setItem(slot, unknownHead());
            return;
        }
        int position = rankOf(ranked, self);
        placeFaction(player, slot, self, position, type);
    }

    private void placeFaction(Player viewer, int slot, Faction faction, int position, Board type) {
        setButton(slot, factionHead(viewer, faction, position, type), event -> {
            if (!(event.getWhoClicked() instanceof Player clicker)) {
                return;
            }
            if (isRightClick(event.getClick())) {
                clicker.closeInventory();
                clicker.performCommand("f who " + faction.getName());
                return;
            }
            openDetail(clicker, faction, type);
        });
    }

    private ItemStack factionHead(Player viewer, Faction faction, int position, Board type) {
        Faction viewerFaction = factionSystem.getFaction(viewer.getUniqueId());
        ChatColor color = viewerFaction == null
                ? ChatColor.WHITE
                : factionSystem.getRelationColor(viewerFaction, faction);
        FactionPlayer leader = faction.getLeader();
        String leaderName = leader != null ? leader.getName() : "Unknown";
        String rankLabel = switch (type) {
            case PVP -> "PVP #";
            case EXPEDITION -> "Expedition #";
            default -> "Base #";
        };
        int shownPosition = position < 1 ? 0 : position;
        String title = colorCode(color) + faction.getName() + " &7(" + rankLabel + shownPosition + ")";

        List<String> lore = new ArrayList<>();
        lore.add(" ");
        lore.add("&6&lLeader");
        lore.add(" &f" + leaderName);
        lore.add(" ");
        lore.add("&6&lStatistics");
        if (type == Board.PVP) {
            lore.add("&c &f• &bPVP Points&7:&f " + Faction.formatPoints(faction.getPvpPoints()));
            lore.add("&c &f• &aBase Points&7:&f " + Faction.formatPoints(faction.getPoints()));
            lore.add("&c &f• &3Expedition Points&7:&f " + Faction.formatPoints(faction.getExpeditionPoints()));
        } else if (type == Board.EXPEDITION) {
            lore.add("&c &f• &3Expedition Points&7:&f " + Faction.formatPoints(faction.getExpeditionPoints()));
            lore.add("&c &f• &aBase Points&7:&f " + Faction.formatPoints(faction.getPoints()));
            lore.add("&c &f• &bPVP Points&7:&f " + Faction.formatPoints(faction.getPvpPoints()));
        } else {
            lore.add("&c &f• &aBase Points&7:&f " + Faction.formatPoints(faction.getPoints()));
            lore.add("&c &f• &bPVP Points&7:&f " + Faction.formatPoints(faction.getPvpPoints()));
            lore.add("&c &f• &3Expedition Points&7:&f " + Faction.formatPoints(faction.getExpeditionPoints()));
        }
        lore.add("&c &f• &eCore&7: " + (faction.hasCorePlaced() ? "&aPlaced" : "&cNot placed"));
        lore.add("&c &f• &7Land&7:&f " + faction.getLand());
        lore.add("&c &f• &7Power&7:&f " + faction.getPower() + "/" + faction.getMaxPower());
        lore.add(" ");
        lore.add("&fLeft click &7to view " + detailLabel(type) + " information.");
        lore.add("&fRight click &7to view faction information.");

        ItemBuilder builder = new ItemBuilder(Material.SKULL_ITEM)
                .name(title)
                .lore(lore)
                .flag(ItemFlag.HIDE_ATTRIBUTES);
        Player online = leader != null ? leader.getPlayer() : null;
        if (online != null && online.getSkin() != null && !online.getSkin().isEmpty()) {
            builder.texture(online.getSkin());
        } else if (leaderName != null && !leaderName.isBlank()) {
            builder.owner(leaderName);
        }
        return builder.build();
    }

    private void openDetail(Player player, Faction faction, Board type) {
        Menu detail = new Menu(
                "ftop_detail",
                ColorUtil.translate("&6Faction Statistics"),
                27
        );
        ItemStack filler = glass();
        for (int slot = 0; slot < 27; slot++) {
            detail.setItem(slot, filler);
        }
        detail.setItem(4, factionHead(player, faction, rankOf(rankedFor(type == Board.MAIN ? Board.BASE : type), faction),
                type == Board.MAIN ? Board.BASE : type));
        detail.setItem(11, new ItemBuilder(Material.BEACON)
                .name("&aBase Points")
                .lore("&f" + Faction.formatPoints(faction.getPoints()),
                        "&7Main /f top metric.",
                        "&7Core: " + (faction.hasCorePlaced() ? "&aPlaced" : "&cNot placed"))
                .build());
        detail.setItem(13, new ItemBuilder(Material.DIAMOND_SWORD)
                .name("&bPVP Points")
                .lore("&f" + Faction.formatPoints(faction.getPvpPoints()))
                .build());
        detail.setItem(15, new ItemBuilder(Material.COMPASS)
                .name("&3Expedition Points")
                .lore("&f" + Faction.formatPoints(faction.getExpeditionPoints()))
                .build());
        detail.setItem(22, new ItemBuilder(Material.ARROW)
                .name("&eBack")
                .lore("&7Return to the top factions menu.")
                .build());
        detail.setClickHandler(22, event -> {
            if (event.getWhoClicked() instanceof Player viewer) {
                viewer.closeInventory();
            }
        });
        returnOnClose(detail, player);
        detail.open(player);
    }

    private void openBaseInfo(Player player) {
        BasePointsMenu menu = new BasePointsMenu(factionSystem);
        returnOnClose(menu, player);
        menu.openFor(player);
    }

    private void openPvpInfo(Player player) {
        PvpPointsMenu menu = new PvpPointsMenu(factionSystem);
        returnOnClose(menu, player);
        menu.openFor(player);
    }

    private void openExpeditionInfo(Player player) {
        ExpeditionPointsMenu menu = new ExpeditionPointsMenu(factionSystem);
        returnOnClose(menu, player);
        menu.openFor(player);
    }

    private void returnOnClose(Menu child, Player player) {
        child.setCloseHandler(event -> Bukkit.getScheduler().runTask(factionSystem.getPlugin(), () -> {
            if (player.isOnline()) {
                openFor(player);
            }
        }));
    }

    private void setButton(int slot, ItemStack item, java.util.function.Consumer<org.bukkit.event.inventory.InventoryClickEvent> handler) {
        setItem(slot, item);
        setClickHandler(slot, handler);
    }

    private List<Faction> rankedFor(Board type) {
        return switch (type) {
            case PVP -> factionSystem.listFactionsSortedByPvpPoints();
            case EXPEDITION -> factionSystem.listFactionsSortedByExpeditionPoints();
            default -> factionSystem.listFactionsSortedByPoints();
        };
    }

    private void fillGlass() {
        ItemStack filler = glass();
        for (int slot = 0; slot < SIZE; slot++) {
            setItem(slot, filler);
        }
    }

    public enum Board {
        MAIN,
        BASE,
        PVP,
        EXPEDITION
    }
}

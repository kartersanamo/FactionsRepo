package com.kartersanamo.faction.menu;

import com.kartersanamo.core.config.PluginConfig;
import com.kartersanamo.core.menu.Menu;
import com.kartersanamo.core.util.ColorUtil;
import com.kartersanamo.core.util.ItemBuilder;
import com.kartersanamo.faction.model.Faction;
import com.kartersanamo.faction.systems.FactionSystem;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class PvpPointsMenu extends Menu {
    private static final int[] AWARD_SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 32, 33, 34,
            37, 38, 39, 40, 41, 42, 43
    };

    private final FactionSystem factionSystem;
    private final PluginConfig config;

    public PvpPointsMenu(FactionSystem factionSystem) {
        super("pvp_points", ColorUtil.translate("&bPVP Points"), 54);
        this.factionSystem = factionSystem;
        this.config = new PluginConfig(factionSystem.getPlugin());
        build();
    }

    private static String intervalLabel(int minutes) {
        if (minutes <= 0) {
            return "";
        }
        return "(" + minutes + " Minutes)";
    }

    private double amount(String path, double fallback) {
        return config.getDouble("pvp-points." + path, fallback);
    }

    private int minutes(String path, int fallback) {
        return config.getInt("pvp-points." + path, fallback);
    }

    private void build() {
        ItemStack filler = new ItemBuilder(Material.STAINED_GLASS_PANE)
                .data((short) 15)
                .name("&8")
                .build();
        for (int slot = 0; slot < 54; slot++) {
            setItem(slot, filler);
        }

        int index = 0;
        index = setAward(index, Material.WOOL, (short) 14, false, "KOTH Capture", "", amount("koth-capture", 50));
        index = setAward(index, Material.ENDER_PEARL, (short) 0, false, "Warp KOTH Capture", "", amount("warp-koth-capture", 75));
        index = setAward(index, Material.GLOWSTONE, (short) 0, false, "Warp Mountain Win", "", amount("warp-mountain-win", 100));
        index = setAward(index, Material.GLOWSTONE_DUST, (short) 0, false, "Warp Mountain Mining", "", amount("warp-mountain-mining", 1));
        index = setAward(index, Material.CHEST, (short) 0, false, "Warp Mountain Chests", "", amount("warp-mountain-chests", 1));
        index = setAward(index, Material.BLAZE_POWDER, (short) 0, false, "Hardpoint Win", "", amount("hardpoint-win", 50));
        index = setAward(index, Material.BLAZE_ROD, (short) 0, false, "Warp Hardpoint Win", "", amount("warp-hardpoint-win", 75));
        index = setAward(index, Material.OBSIDIAN, (short) 0, false, "DTC Win", "", amount("dtc-win", 50));
        index = setAward(index, Material.BOAT, (short) 0, false, "Secure the Ship Win", "", amount("secure-the-ship-win", 50));
        index = setAward(index, Material.BANNER, (short) 0, false, "Capture the Flag Win", "", amount("capture-the-flag-win", 50));
        index = setAward(index, Material.FIREWORK_CHARGE, (short) 0, false, "Oddball Win", "", amount("oddball-win", 50));
        index = setAward(index, Material.CHEST, (short) 0, false, "Dead Mans Chest Win", "", amount("dead-mans-chest-win", 50));
        index = setAward(index, Material.DIAMOND_CHESTPLATE, (short) 0, true, "Ferocity Win", "", amount("ferocity-win", 1000));
        setItem(AWARD_SLOTS[index++], new ItemBuilder(Material.GOLD_SWORD)
                .name("&aPlayer Kill")
                .lore(
                        "&ePvP Top #1 &7(&f+" + Faction.formatPoints(amount("player-kill-rank-1", 3)) + " &bPVP Points&7)",
                        "&ePvP Top #2 &7(&f+" + Faction.formatPoints(amount("player-kill-rank-2", 2)) + " &bPVP Points&7)",
                        "&ePvP Top #3 - All &7(&f+" + Faction.formatPoints(amount("player-kill-rank-3", 1)) + " &bPVP Point&7)"
                )
                .build());
        index = setAward(index, Material.BEACON, (short) 0, false, "Warzone Boss Kill", "", amount("warzone-boss-kill", 50));
        index = setAward(index, Material.SKULL_ITEM, (short) 3, false, "Cerberus Kill", "", amount("cerberus-kill", 50));
        index = setAward(index, Material.DIAMOND_SWORD, (short) 0, true, "Citadel Capture", "", amount("citadel-capture", 1000));
        index = setAward(index, Material.ENDER_PORTAL_FRAME, (short) 0, true, "Conquest Capture", "", amount("conquest-capture", 1000));
        index = setAward(index, Material.NETHER_STAR, (short) 0, false, "Holding an Outpost",
                intervalLabel(minutes("holding-outpost-interval-minutes", 60)),
                amount("holding-outpost", 3));
        index = setAward(index, Material.WATER_BUCKET, (short) 0, false, "Holding a Stronghold",
                intervalLabel(minutes("holding-stronghold-interval-minutes", 15)),
                amount("holding-stronghold", 3));
        setItem(AWARD_SLOTS[index++], new ItemBuilder(Material.INK_SACK)
                .data((short) 1)
                .name("&cPlayer Death")
                .lore(
                        "&ePvP Top #1 - 5 &7(&f-" + Faction.formatPoints(amount("player-death-percent", 1))
                                + "% &bof PVP Points&7 in Warzone)",
                        "&ePvP Top #6 - All &7(&fNo Penalty&7)"
                )
                .build());
        index = setAward(index, Material.DIAMOND_SWORD, (short) 0, false, "BYOG Faction Tournament", "", amount("byog-tournament", 125));
        setAward(index, Material.BEACON, (short) 0, false, "Monument Victory", "", amount("monument-victory", 250));

        setItem(4, new ItemBuilder(Material.SIGN)
                .name("&bPVP Points")
                .lore(
                        "&7PVP Points determine the best",
                        "&7PvP factions on the server."
                )
                .build());
    }

    public void openFor(Player player) {
        Faction faction = factionSystem.getFaction(player.getUniqueId());
        if (faction != null) {
            setItem(49, new ItemBuilder(Material.SIGN)
                    .name("&a" + faction.getName())
                    .lore("&7PVP Points: &f" + Faction.formatPoints(faction.getPvpPoints()))
                    .build());
        } else {
            setItem(49, new ItemBuilder(Material.SIGN)
                    .name("&aManual Edits")
                    .lore("&7PVP Points are stored per faction.")
                    .build());
        }
        open(player);
    }

    private int setAward(int index, Material material, short data, boolean glow, String name, String extra, double amount) {
        if (index < 0 || index >= AWARD_SLOTS.length) {
            return index;
        }
        String displayName = (amount > 0D ? "&a" : "&c") + name;
        if (extra != null && !extra.isEmpty()) {
            displayName += " " + extra;
        }
        ItemBuilder builder = new ItemBuilder(material)
                .data(data)
                .name(displayName)
                .lore("&f" + (amount > 0D ? "+" : "") + Faction.formatPoints(amount) + " &bPVP Points");
        if (glow) {
            builder.glow();
        }
        setItem(AWARD_SLOTS[index], builder.build());
        return index + 1;
    }
}
